package com.example.books;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;

@Schema(description = "Validation problem with the invalid request fields.")
public record ValidationProblem(
        @Schema(description = "URI identifying the problem type.", example = "about:blank")
        String type,
        @Schema(description = "Short, human-readable problem summary.",
                example = "Request validation failed")
        String title,
        @Schema(description = "HTTP status code.", example = "400")
        int status,
        @Schema(description = "Human-readable explanation.",
                example = "One or more request fields are invalid.")
        String detail,
        @Schema(description = "Invalid fields and their validation messages.")
        List<FieldError> errors) {
    @Schema(description = "Validation message for a single request field.")
    public record FieldError(
            @Schema(description = "Name of the invalid field.", example = "isbn")
            String field,
            @Schema(description = "Reason the supplied value was rejected.",
                    example = "must be a valid ISBN-10 or ISBN-13")
            String message) {
    }
}
