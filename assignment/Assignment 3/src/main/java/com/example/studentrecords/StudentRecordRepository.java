package com.example.studentrecords;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class StudentRecordRepository {
    private final Map<String, Student> students = new LinkedHashMap<>();

    public void addStudent(Student student) {
        if (student == null) {
            throw new IllegalArgumentException("Student must not be null");
        }
        if (students.putIfAbsent(student.id(), student) != null) {
            throw new IllegalArgumentException("Student ID already exists: " + student.id());
        }
    }

    public Optional<Student> findById(String id) {
        return Optional.ofNullable(students.get(id));
    }

    public List<Student> findAll() {
        return List.copyOf(students.values());
    }
}
