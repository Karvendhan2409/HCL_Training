package com.example.studentrecords;

public record Student(String id, String name, String course) {
    public Student {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Student ID must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (course == null || course.isBlank()) {
            throw new IllegalArgumentException("Course must not be blank");
        }
    }
}
