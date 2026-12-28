package com.hcl.training.assignment8.controller;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record GradeRequest(
        @NotNull @Min(0) @Max(100) Integer marks) {
}
