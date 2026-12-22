package com.example.books;

import com.example.books.validation.ValidIsbn;
import jakarta.validation.constraints.Pattern;

public record BookPatchRequest(
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") String title,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") String author,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank")
        @ValidIsbn String isbn,
        @Pattern(regexp = "(?s).*\\S.*", message = "must not be blank") String genre) {
}
