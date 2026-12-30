package com.example.day34;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;

@Schema(description = "Fields required to create or replace a product.")
public record ProductRequest(
        @Schema(description = "Display name.", example = "Demo keyboard",
                requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank @Size(max = 120) String name,
        @Schema(description = "Unique SKU; normalized to uppercase.",
                example = "DEMO-KEY-01", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotBlank
        @Size(max = 32)
        @Pattern(regexp = "[A-Za-z0-9][A-Za-z0-9._-]{2,31}",
                message = "must be 3-32 letters, digits, dots, underscores, or hyphens")
        String sku,
        @Schema(description = "Price greater than zero with at most two decimal places.",
                example = "49.99", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @DecimalMin("0.01") @Digits(integer = 10, fraction = 2) BigDecimal price,
        @Schema(description = "Available quantity; zero is allowed.",
                example = "12", requiredMode = Schema.RequiredMode.REQUIRED)
        @NotNull @PositiveOrZero Integer quantity) {
}
