package com.example.books;

import com.example.books.validation.ValidIsbn;
import jakarta.validation.constraints.Pattern;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Optional fields to update. Include at least one non-blank field.")
public record BookPatchRequest(
        @Schema(description = "Replacement title.", example = "The Hobbit: Illustrated Edition",
                pattern = "[\\s\\S]*\\S[\\s\\S]*")
        @Pattern(regexp = "[\\s\\S]*\\S[\\s\\S]*", message = "must not be blank") String title,
        @Schema(description = "Replacement author.", example = "J. R. R. Tolkien",
                pattern = "[\\s\\S]*\\S[\\s\\S]*")
        @Pattern(regexp = "[\\s\\S]*\\S[\\s\\S]*", message = "must not be blank") String author,
        @Schema(description = "Replacement valid ISBN-10 or ISBN-13.",
                example = "978-0-261-10221-7", pattern = "[\\s\\S]*\\S[\\s\\S]*")
        @Pattern(regexp = "[\\s\\S]*\\S[\\s\\S]*", message = "must not be blank")
        @ValidIsbn String isbn,
        @Schema(description = "Replacement genre.", example = "Fantasy",
                pattern = "[\\s\\S]*\\S[\\s\\S]*")
        @Pattern(regexp = "[\\s\\S]*\\S[\\s\\S]*", message = "must not be blank") String genre) {
}
