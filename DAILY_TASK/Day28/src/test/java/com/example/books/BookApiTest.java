package com.example.books;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BookApiTest {
    private static final String BOOKS_URL = "/api/v1/books";
    private static final String BOOK_JSON = """
            {
              "title": "The Hobbit",
              "author": "J. R. R. Tolkien",
              "isbn": "978-0547928227",
              "genre": "Fantasy"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Test
    void supportsBookCrudSearchAndHttpStatuses() throws Exception {
        String location = mockMvc.perform(post(BOOKS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(BOOK_JSON))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", containsString(BOOKS_URL + "/")))
                .andExpect(jsonPath("$.title").value("The Hobbit"))
                .andReturn()
                .getResponse()
                .getHeader("Location");

        mockMvc.perform(get(BOOKS_URL)
                        .param("q", "tolkien")
                        .param("genre", "fantasy"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].author").value("J. R. R. Tolkien"));

        mockMvc.perform(get(location))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.isbn").value("978-0547928227"));

        mockMvc.perform(put(location)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": "The Hobbit: There and Back Again",
                                  "author": "J. R. R. Tolkien",
                                  "isbn": "978-0547928227",
                                  "genre": "Fantasy"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("The Hobbit: There and Back Again"));

        mockMvc.perform(delete(location))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        mockMvc.perform(get(location))
                .andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankBookFields() throws Exception {
        mockMvc.perform(post(BOOKS_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "title": " ",
                                  "author": "Author",
                                  "isbn": "123",
                                  "genre": "Fiction"
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundWhenDeletingUnknownBook() throws Exception {
        mockMvc.perform(delete(BOOKS_URL + "/999999"))
                .andExpect(status().isNotFound());
    }
}
