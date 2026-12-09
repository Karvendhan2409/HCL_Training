package com.example.assignment4;

import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class GradeCalculator {
    public double calculateAverage(String studentName, List<Integer> marks) {
        if (StringUtils.isBlank(studentName)) {
            throw new IllegalArgumentException("student name must not be blank");
        }
        if (marks == null || marks.isEmpty()) {
            throw new IllegalArgumentException("marks must not be null or empty");
        }

        int total = marks.stream().mapToInt(Integer::intValue).sum();
        return total / (double) marks.size();
    }
}
