package com.example.studentrecords;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class StudentRecordRepositoryTest {
    @Test
    void addsAndFindsStudentById() {
        StudentRecordRepository records = new StudentRecordRepository();
        Student student = new Student("S1001", "Asha Kumar", "Computer Science");

        records.addStudent(student);

        assertEquals(student, records.findById("S1001").orElseThrow());
    }

    @Test
    void returnsEmptyWhenIdIsUnknown() {
        assertFalse(new StudentRecordRepository().findById("missing").isPresent());
    }

    @Test
    void rejectsDuplicateStudentIds() {
        StudentRecordRepository records = new StudentRecordRepository();
        records.addStudent(new Student("S1001", "Asha Kumar", "Computer Science"));

        assertThrows(IllegalArgumentException.class,
                () -> records.addStudent(new Student("S1001", "Ravi Patel", "Mathematics")));
    }
}
