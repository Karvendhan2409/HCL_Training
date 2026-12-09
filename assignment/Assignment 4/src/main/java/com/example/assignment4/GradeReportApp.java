package com.example.assignment4;

import java.util.List;
import java.util.Locale;

public class GradeReportApp {
    public static void main(String[] args) {
        String studentName = "Asha";
        double average = new GradeCalculator().calculateAverage(
                studentName, List.of(80, 81, 90));

        System.out.printf(Locale.ROOT, "Student: %s%nAverage: %.2f%n",
                studentName, average);
    }
}
