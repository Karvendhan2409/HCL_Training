package com.hcl.training.assignment8.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class GradeCalculatorTest {

    private final GradeCalculator calculator = new GradeCalculator();

    @ParameterizedTest
    @CsvSource({
            "0, F",
            "49, F",
            "50, B",
            "74, B",
            "75, A",
            "100, A"
    })
    void assignsGradeAtBoundaryMarks(int marks, String expectedGrade) {
        assertEquals(expectedGrade, calculator.calculateGrade(marks));
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101})
    void rejectsMarksOutsideTheSupportedRange(int marks) {
        assertThrows(IllegalArgumentException.class, () -> calculator.calculateGrade(marks));
    }
}
