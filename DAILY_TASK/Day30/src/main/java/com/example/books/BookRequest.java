package com.example.books;

import jakarta.validation.constraints.NotBlank;
import com.example.books.validation.ValidIsbn;

public record BookRequest(
        @NotBlank String title,
        @NotBlank String author,
        @NotBlank @ValidIsbn String isbn,
        @NotBlank String genre) {
}
