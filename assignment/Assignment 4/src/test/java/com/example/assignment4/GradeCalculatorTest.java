package com.example.assignment4;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;
import org.junit.jupiter.api.Test;

class GradeCalculatorTest {
    private final GradeCalculator calculator = new GradeCalculator();

    @Test
    void calculatesFractionalAverageWithoutTruncation() {
        assertEquals(83.6666666667,
                calculator.calculateAverage("Asha", List.of(80, 81, 90)),
                0.000000001);
    }

    @Test
    void rejectsBlankStudentName() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateAverage(" ", List.of(80, 90)));
    }

    @Test
    void rejectsEmptyMarks() {
        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateAverage("Asha", List.of()));
    }
}
