package com.example.books;

import jakarta.validation.Valid;
import java.net.URI;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping(path = "/api/v1/books",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
@Tag(name = "Books", description = "Create, search, update, and remove books.")
public class BookController {
    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(summary = "List and search books",
            description = "Returns a sorted page of persisted books. Search and field filters can be combined.")
    @ApiResponse(responseCode = "200", description = "Matching page of books.")
    @ApiResponse(responseCode = "406", description = "Requested response format is not supported.")
    public PageResponse<Book> findBooks(
            @Parameter(description = "Case-insensitive search across title, author, ISBN, and genre.",
                    example = "tolkien")
            @RequestParam(required = false) String q,
            @Parameter(description = "Case-insensitive exact title filter.", example = "The Hobbit")
            @RequestParam(required = false) String title,
            @Parameter(description = "Case-insensitive author substring filter.",
                    example = "J. R. R. Tolkien")
            @RequestParam(required = false) String author,
            @Parameter(description = "Case-insensitive exact genre filter.", example = "Fantasy")
            @RequestParam(required = false) String genre,
            @Parameter(description = "Zero-based page number.", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Page size from 1 to 100.", example = "20")
            @RequestParam(defaultValue = "20") int size,
            @Parameter(description = "Sort field and direction; supported fields: id, title, author, isbn, genre, available, version.",
                    example = "title,asc")
            @RequestParam(defaultValue = "id,asc") String sort) {
        return PageResponse.from(bookService.findBooks(q, title, author, genre, page, size, sort));
    }

    @PostMapping("/{id}/borrow")
    @Operation(summary = "Borrow a book",
            description = "Creates a loan and marks the book unavailable in one transaction.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Book borrowed."),
        @ApiResponse(responseCode = "404", description = "No book exists with this ID."),
        @ApiResponse(responseCode = "409", description = "Book is already borrowed or a version conflict occurred.")
    })
    public Book borrowBook(
            @Parameter(description = "Generated book ID.", example = "1")
            @PathVariable long id,
            @Valid @RequestBody BorrowRequest request) {
        return bookService.borrow(id, request.borrower());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get a book", description = "Returns a single book by its generated ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Book found.",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = Book.class),
                        examples = @ExampleObject(value = """
                                {"id": 1, "title": "The Hobbit", "author": "J. R. R. Tolkien",
                                 "isbn": "978-0-306-40615-7", "genre": "Fantasy"}
                                """))),
        @ApiResponse(responseCode = "404", description = "No book exists with this ID.",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ApiProblem.class),
                        examples = @ExampleObject(value = """
                                {"type":"about:blank","title":"Not Found","status":404,
                                 "detail":"Book not found: 42"}
                                """)))
    })
    public Book findBook(
            @Parameter(description = "Generated book ID.", example = "1")
            @PathVariable long id) {
        return bookService.findBook(id);
    }

    @PostMapping
    @Operation(summary = "Create a book",
            description = "Creates a book and returns its representation and Location header.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Book created.",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = Book.class),
                        examples = @ExampleObject(value = """
                                {"id": 1, "title": "The Hobbit", "author": "J. R. R. Tolkien",
                                 "isbn": "978-0-306-40615-7", "genre": "Fantasy"}
                                """))),
        @ApiResponse(responseCode = "400", description = "Request fields are invalid.",
                content = @Content(mediaType = "application/problem+json",
                schema = @Schema(type = "object",
                        anyOf = {ValidationProblem.class, ApiProblem.class}),
                        examples = @ExampleObject(value = """
                                {"type":"about:blank","title":"Request validation failed","status":400,
                                 "detail":"One or more request fields are invalid.",
                                 "errors":[{"field":"isbn","message":"must be a valid ISBN-10 or ISBN-13"}]}
                                """)))
    })
    public ResponseEntity<Book> createBook(
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Book fields to create.",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookRequest.class),
                            examples = @ExampleObject(value = """
                                    {"title":"The Hobbit","author":"J. R. R. Tolkien",
                                     "isbn":"978-0-306-40615-7","genre":"Fantasy"}
                                    """)))
            @Valid @RequestBody BookRequest request) {
        Book created = bookService.create(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.getId())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Replace a book",
            description = "Replaces all editable fields. Every field is required.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Book replaced.",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = Book.class))),
        @ApiResponse(responseCode = "400", description = "Request fields are invalid.",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(type = "object",
                                anyOf = {ValidationProblem.class, ApiProblem.class}))),
        @ApiResponse(responseCode = "404", description = "No book exists with this ID.",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ApiProblem.class)))
    })
    public Book replaceBook(
            @Parameter(description = "Generated book ID.", example = "1")
            @PathVariable long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Complete replacement book fields.",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookRequest.class),
                            examples = @ExampleObject(value = """
                                    {"title":"The Hobbit","author":"J. R. R. Tolkien",
                                     "isbn":"978-0-306-40615-7","genre":"Fantasy"}
                                    """)))
            @Valid @RequestBody BookRequest request) {
        return bookService.replace(id, request);
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Partially update a book",
            description = "Updates only supplied fields; at least one non-blank field is required.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Book updated.",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = @Schema(implementation = Book.class))),
        @ApiResponse(responseCode = "400", description = "No fields supplied or a field is invalid.",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(type = "object",
                                anyOf = {ValidationProblem.class, ApiProblem.class}))),
        @ApiResponse(responseCode = "404", description = "No book exists with this ID.",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ApiProblem.class)))
    })
    public Book patchBook(
            @Parameter(description = "Generated book ID.", example = "1")
            @PathVariable long id,
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "One or more non-blank fields to update.",
                    required = true,
                    content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = BookPatchRequest.class),
                            examples = @ExampleObject(value = """
                                    {"genre":"Fantasy"}
                                    """)))
            @Valid @RequestBody BookPatchRequest request) {
        return bookService.patch(id, request);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a book", description = "Permanently removes a book from this process.")
    @ApiResponses({
        @ApiResponse(responseCode = "204", description = "Book deleted."),
        @ApiResponse(responseCode = "409", description = "Borrowed books cannot be deleted."),
        @ApiResponse(responseCode = "404", description = "No book exists with this ID.",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ApiProblem.class)))
    })
    public ResponseEntity<Void> deleteBook(
            @Parameter(description = "Generated book ID.", example = "1")
            @PathVariable long id) {
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
