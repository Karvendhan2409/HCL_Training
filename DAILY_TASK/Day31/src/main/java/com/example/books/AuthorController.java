package com.example.books;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/authors",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
@Tag(name = "Authors", description = "Discover authors represented in the current book catalog.")
public class AuthorController {
    private final BookService bookService;

    public AuthorController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping
    @Operation(summary = "List authors",
            description = "Lists distinct authors with at least one book, in generated ID order.")
    @ApiResponse(responseCode = "200", description = "Authors with one or more books.",
            content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                    array = @ArraySchema(schema = @Schema(implementation = Author.class)),
                    examples = @ExampleObject(value = """
                            [{"id":1,"name":"J. R. R. Tolkien"}]
                            """)))
    @ApiResponse(responseCode = "406", description = "Requested response format is not supported.")
    public List<Author> findAuthors() {
        return bookService.findAuthors();
    }

    @GetMapping("/{authorId}/books")
    @Operation(summary = "List an author's books",
            description = "Returns all books for an active author ID.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Books by this author.",
                content = @Content(mediaType = MediaType.APPLICATION_JSON_VALUE,
                array = @ArraySchema(schema = @Schema(implementation = Book.class)),
                        examples = @ExampleObject(value = """
                                [{"id":1,"title":"The Hobbit","author":"J. R. R. Tolkien",
                                  "isbn":"978-0-306-40615-7","genre":"Fantasy"}]
                                """))),
        @ApiResponse(responseCode = "404", description = "Author does not exist or has no books.",
                content = @Content(mediaType = "application/problem+json",
                        schema = @Schema(implementation = ApiProblem.class),
                        examples = @ExampleObject(value = """
                                {"type":"about:blank","title":"Not Found","status":404,
                                 "detail":"Author not found: 42"}
                                """)))
    })
    public List<Book> findBooksByAuthor(
            @Parameter(description = "Generated ID of an active author.", example = "1")
            @PathVariable long authorId) {
        return bookService.findBooksByAuthor(authorId);
    }
}
