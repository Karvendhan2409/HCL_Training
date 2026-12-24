package com.example.books;

import jakarta.validation.constraints.NotBlank;
import com.example.books.validation.ValidIsbn;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Required fields for creating or replacing a book.")
public record BookRequest(
        @Schema(description = "Book title.", example = "The Hobbit",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String title,
        @Schema(description = "Author's display name.", example = "J. R. R. Tolkien",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String author,
        @Schema(description = "Valid ISBN-10 or ISBN-13; spaces and hyphens are accepted.",
                example = "978-0-306-40615-7", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @ValidIsbn String isbn,
        @Schema(description = "Book genre.", example = "Fantasy",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank String genre) {
}
