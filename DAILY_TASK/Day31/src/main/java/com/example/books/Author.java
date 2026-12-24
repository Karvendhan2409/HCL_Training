package com.example.books;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "An author with at least one book in the in-memory catalog.")
public record Author(long id, String name) {
}
