package com.hcl.training.students.dto;

public record StudentResponse(
    Long id,
    String firstName,
    String lastName,
    String email,
    String course,
    Integer age
) {
}
