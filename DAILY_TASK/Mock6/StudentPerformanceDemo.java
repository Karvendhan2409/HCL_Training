package Mock6;

import java.util.List;

public final class StudentPerformanceDemo {
    private StudentPerformanceDemo() {
    }

    public static void main(String[] args) {
        StudentAnalyticsService analytics =
                new StudentAnalyticsService(sampleStudents());

        System.out.println("All student records");
        analytics.allStudents().forEach(System.out::println);

        System.out.println("\nStudents above 75%");
        analytics.studentsWithPercentageAbove(75)
                .forEach(student -> System.out.printf(
                        "- %s: %.2f%%%n",
                        student.name(),
                        student.percentage()));

        System.out.printf("%nAverage mark across all subjects: %.2f%n",
                analytics.averageMarks());

        System.out.println("\nHighest-scoring student");
        analytics.highestScoringStudent()
                .ifPresentOrElse(
                        student -> System.out.printf(
                                "- %s with %d marks%n",
                                student.name(),
                                student.totalMarks()),
                        () -> System.out.println("- No student records available"));

        System.out.println("\nStudents grouped by department");
        analytics.groupByDepartment().entrySet().stream()
                .sorted(java.util.Map.Entry.comparingByKey())
                .forEach(entry -> System.out.printf(
                        "- %s: %s%n",
                        entry.getKey(),
                        entry.getValue().stream()
                                .map(Student::name)
                                .toList()));

        System.out.println("\nRanking by total marks");
        analytics.sortByTotalMarksDescending()
                .forEach(student -> System.out.printf(
                        "- %s: %d%n",
                        student.name(),
                        student.totalMarks()));

        System.out.println("\nOptional lookup for missing student");
        analytics.findById("S999")
                .map(Student::name)
                .ifPresentOrElse(
                        System.out::println,
                        () -> System.out.println("- Student S999 was not found"));

        System.out.println("\nAsynchronous performance report");
        System.out.println(analytics.generatePerformanceReportAsync().join());
    }

    static List<Student> sampleStudents() {
        return List.of(
                new Student("S001", "Aarav Sharma", "CSE", 4,
                        List.of(88, 92, 85)),
                new Student("S002", "Ananya Rao", "ECE", 4,
                        List.of(79, 82, 76)),
                new Student("S003", "Bhavesh Singh", "ME", 4,
                        List.of(68, 72, 70)),
                new Student("S004", "Chloe D'Souza", "CSE", 4,
                        List.of(91, 89, 94)),
                new Student("S005", "David Kumar", "ECE", 4,
                        List.of(74, 77, 80)),
                new Student("S006", "Diya Patel", "IT", 4,
                        List.of(86, 90, 88)),
                new Student("S007", "Ethan Nair", "ME", 4,
                        List.of(65, 69, 71)),
                new Student("S008", "Farah Khan", "CSE", 4,
                        List.of(84, 81, 87)),
                new Student("S009", "Gaurav Mehta", "IT", 4,
                        List.of(78, 75, 82)),
                new Student("S010", "Hannah George", "ECE", 4,
                        List.of(93, 95, 90)),
                new Student("S011", "Ishaan Verma", "ME", 4,
                        List.of(73, 76, 75)),
                new Student("S012", "Jaya Reddy", "IT", 4,
                        List.of(89, 86, 92)));
    }
}
