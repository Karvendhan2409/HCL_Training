package com.example.books;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "A book stored in the in-memory catalog.")
public record Book(long id, String title, String author, String isbn, String genre) {
}
