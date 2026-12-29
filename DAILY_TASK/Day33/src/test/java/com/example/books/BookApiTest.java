package com.example.books;

import com.example.books.repository.BookRepository;
import com.example.books.repository.LoanRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.flywaydb.core.Flyway;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import static org.hamcrest.Matchers.containsString;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class BookApiTest {
    private static final String BOOKS_URL = "/api/v1/books";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private BookService bookService;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @MockitoSpyBean
    private LoanRepository loanRepository;

    @Autowired
    private Flyway flyway;

    @Test
    void appliesFlywaySchemaAndUsesFetchJoinedSearchQuery() throws Exception {
        assertEquals("2", flyway.info().current().getVersion().getVersion());

        Book book = createBook("Hibernate persistence sentinel", "Repository Searcher",
                "978-0-306-40615-7");

        assertTrue(bookRepository.searchBooks(
                        null, null, "SEARCHER", null,
                        org.springframework.data.domain.PageRequest.of(0, 20))
                .stream().anyMatch(result -> result.getId().equals(book.getId())));

        mockMvc.perform(get(BOOKS_URL)
                        .param("q", "persistence sentinel")
                        .param("genre", "Fiction"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(book.getId()))
                .andExpect(jsonPath("$.content[0].author").value("Repository Searcher"));
    }

    @Test
    void publishesDocumentedOpenApiWithExamplesAndErrorResponses() throws Exception {
        MvcResult result = mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.info.title").value("Books API"))
                .andExpect(jsonPath("$.components.schemas.Book.properties.authorEntity").doesNotExist())
                .andExpect(jsonPath("$.paths['/api/v1/books'].get.description")
                        .value(containsString("filters can be combined")))
                .andExpect(jsonPath("$.paths['/api/v1/books'].post.requestBody.content"
                        + "['application/json'].example.title").value("The Hobbit"))
                .andExpect(jsonPath("$.paths['/api/v1/books'].post.responses['400']"
                        + ".content['application/problem+json'].example.status").value(400))
                .andExpect(jsonPath("$.paths['/api/v1/books/{id}'].get.responses['404']"
                        + ".content['application/problem+json']").exists())
                .andReturn();

        JsonNode paths = objectMapper.readTree(result.getResponse().getContentAsString()).path("paths");
        JsonNode responseSchema = paths.path("/api/v1/books").path("get").path("responses")
                .path("200").path("content").path("application/json").path("schema");
        assertTrue(responseSchema.has("$ref") || responseSchema.has("properties"));
        assertTrue(paths.path("/api/v1/books").path("get").path("parameters").toString()
                .contains("\"name\":\"page\""));
    }

    @Test
    void negotiatesJsonAndXmlWithAcceptHeader() throws Exception {
        Book book = createBook("Books in Both Formats", "Format Author", "978-0-306-40615-7");

        mockMvc.perform(get(BOOKS_URL + "/" + book.getId()).accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.title").value("Books in Both Formats"))
                .andExpect(jsonPath("$.authorId").doesNotExist());

        mockMvc.perform(get(BOOKS_URL + "/" + book.getId()).accept(MediaType.APPLICATION_XML))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_XML))
                .andExpect(content().string(containsString("<title>Books in Both Formats</title>")));
    }

    @Test
    void patchesOnlyProvidedFieldsAndRejectsEmptyOrBlankUpdates() throws Exception {
        Book book = createBook("Original title", "Original author", "9780306406157");

        mockMvc.perform(patch(BOOKS_URL + "/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "Updated title"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Updated title"))
                .andExpect(jsonPath("$.author").value("Original author"))
                .andExpect(jsonPath("$.genre").value("Fiction"));

        mockMvc.perform(patch(BOOKS_URL + "/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch(BOOKS_URL + "/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " "
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findsBooksByGeneratedAuthorId() throws Exception {
        createBook("First nested book", "Nested Author", "0306406152");
        createBook("Second nested book", "nested author", "9780131103627");

        long authorId = findAuthorId("Nested Author");

        mockMvc.perform(get("/api/v1/authors/{authorId}/books", authorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("First nested book"))
                .andExpect(jsonPath("$[1].title").value("Second nested book"));
    }

    @Test
    void patchingAuthorMovesBookToTheNewAuthorsBooks() throws Exception {
        Book book = createBook("Author change book", "Previous Author", "9780201633610");

        mockMvc.perform(patch(BOOKS_URL + "/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "author": "Replacement Author"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.author").value("Replacement Author"));

        long replacementAuthorId = findAuthorId("Replacement Author");
        mockMvc.perform(get("/api/v1/authors/{authorId}/books", replacementAuthorId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(book.getId()));
    }

    @Test
    void returnsNotFoundForUnknownAuthor() throws Exception {
        mockMvc.perform(get("/api/v1/authors/999999/books"))
                .andExpect(status().isNotFound());
    }

    @Test
    void returnsProblemDetailWithFieldErrorsForInvalidBookRequest() throws Exception {
        mockMvc.perform(post(BOOKS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "author": "",
                                  "isbn": "9780306406158",
                                  "genre": " "
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(content().contentTypeCompatibleWith("application/problem+json"))
                .andExpect(jsonPath("$.title").value("Request validation failed"))
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.errors.length()").value(4))
                .andExpect(jsonPath("$.errors[?(@.field == 'isbn')]").exists());
    }

    @Test
    void acceptsIsbn10AndIsbn13AndRejectsInvalidPatchIsbn() throws Exception {
        createBook("ISBN-10 book", "ISBN Author", "0-306-40615-2");
        Book book = createBook("ISBN-13 book", "ISBN Author", "978-0-306-40615-7");

        mockMvc.perform(patch(BOOKS_URL + "/" + book.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "isbn": "9780306406158"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[?(@.field == 'isbn')]").exists());
    }

    @Test
    void returnsPagedAndSortedBooksAndRejectsUnsupportedSorts() throws Exception {
        createBook("Pagination marker C", "Pagination Author", "9780306406157");
        createBook("Pagination marker A", "Pagination Author", "9780131103627");
        createBook("Pagination marker B", "Pagination Author", "9780201633610");

        mockMvc.perform(get(BOOKS_URL)
                        .param("q", "Pagination marker")
                        .param("page", "0")
                        .param("size", "2")
                        .param("sort", "title,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.content[0].title").value("Pagination marker C"))
                .andExpect(jsonPath("$.content[1].title").value("Pagination marker B"))
                .andExpect(jsonPath("$.totalElements").value(3))
                .andExpect(jsonPath("$.totalPages").value(2));

        mockMvc.perform(get(BOOKS_URL).param("sort", "unknown,asc"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get(BOOKS_URL)
                        .param("q", "Pagination marker")
                        .param("sort", "author,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(3));
    }

    @Test
    void borrowingCreatesLoanAndRejectsAnAlreadyBorrowedBook() throws Exception {
        Book book = createBook("Borrowable book", "Borrow Author", "9780306406157");

        mockMvc.perform(post(BOOKS_URL + "/" + book.getId() + "/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"borrower\":\"Reader One\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.available").value(false))
                .andExpect(jsonPath("$.version").value(1));

        mockMvc.perform(delete(BOOKS_URL + "/" + book.getId()))
                .andExpect(status().isConflict());

        mockMvc.perform(post(BOOKS_URL + "/" + book.getId() + "/borrow")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"borrower\":\"Reader Two\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void rollsBackBookAvailabilityWhenLoanSaveFails() throws Exception {
        Book book = createBook("Rollback book", "Rollback Author", "9780306406157");
        doThrow(new DataIntegrityViolationException("Simulated loan insert failure"))
                .when(loanRepository).saveAndFlush(any(Loan.class));

        assertThrows(DataIntegrityViolationException.class,
                () -> bookService.borrow(book.getId(), "Failure Test"));

        assertTrue(bookRepository.findByIdWithAuthor(book.getId()).orElseThrow().isAvailable());
        verify(loanRepository).saveAndFlush(any(Loan.class));
    }

    @Test
    void demonstratesOptimisticLockConflictForStaleBookVersion() throws Exception {
        Book created = createBook("Versioned book", "Version Author", "9780306406157");
        Book stale = bookRepository.findByIdWithAuthor(created.getId()).orElseThrow();
        TransactionTemplate transactionTemplate = new TransactionTemplate(transactionManager);

        transactionTemplate.executeWithoutResult(status -> {
            Book current = bookRepository.findByIdWithAuthor(created.getId()).orElseThrow();
            current.setGenre("Fresh update");
        });
        stale.setGenre("Stale update");

        assertThrows(ObjectOptimisticLockingFailureException.class,
                () -> transactionTemplate.executeWithoutResult(status ->
                        bookRepository.saveAndFlush(stale)));
        assertEquals("Fresh update",
                bookRepository.findByIdWithAuthor(created.getId()).orElseThrow().getGenre());
    }

    private Book createBook(String title, String author, String isbn) throws Exception {
        String request = objectMapper.writeValueAsString(
                new BookRequest(title, author, isbn, "Fiction"));
        MvcResult result = mockMvc.perform(post(BOOKS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readValue(result.getResponse().getContentAsString(), Book.class);
    }

    private long findAuthorId(String name) throws Exception {
        String authorsJson = mockMvc.perform(get("/api/v1/authors"))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
        JsonNode authors = objectMapper.readTree(authorsJson);
        for (JsonNode author : authors) {
            if (name.equals(author.path("name").asText())) {
                return author.path("id").asLong();
            }
        }
        throw new AssertionError("Author not found: " + name);
    }
}
