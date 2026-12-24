package com.example.books;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "RFC 9457 problem response returned when a request cannot be completed.")
public record ApiProblem(
        @Schema(description = "URI identifying the problem type.", example = "about:blank")
        String type,
        @Schema(description = "Short, human-readable problem summary.", example = "Not Found")
        String title,
        @Schema(description = "HTTP status code.", example = "404")
        int status,
        @Schema(description = "Human-readable explanation.", example = "Book not found: 42")
        String detail) {
}
