package com.example.books;

import java.util.List;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/authors",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class AuthorController {
    private final BookService bookService;

    public AuthorController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    public List<Author> findAuthors() {
        return bookService.findAuthors();
    }

    @GetMapping("/{authorId}/books")
    public List<Book> findBooksByAuthor(@PathVariable long authorId) {
        return bookService.findBooksByAuthor(authorId);
    }
}
