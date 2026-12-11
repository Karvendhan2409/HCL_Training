package Mock6;

import java.util.List;
import java.util.Map;

public final class StudentPerformanceDemoTest {
    private StudentPerformanceDemoTest() {
    }

    public static void main(String[] args) {
        StudentAnalyticsService analytics =
                new StudentAnalyticsService(StudentPerformanceDemo.sampleStudents());

        verifyFilteringAndAverage(analytics);
        verifyTopperAndGrouping(analytics);
        verifySortingAndOptional(analytics);
        verifyAsyncReport(analytics);

        System.out.println("Student performance analytics checks passed.");
    }

    private static void verifyFilteringAndAverage(
            StudentAnalyticsService analytics) {
        List<Student> highPerformers =
                analytics.studentsWithPercentageAbove(75);
        check(highPerformers.size() == 9,
                "Predicate and Streams should retain students above 75%");
        check(Math.abs(analytics.averageMarks() - 81.7222222222) < 0.0001,
                "mapToDouble and average should calculate the overall mark average");
    }

    private static void verifyTopperAndGrouping(
            StudentAnalyticsService analytics) {
        Student topper = analytics.highestScoringStudent().orElseThrow();
        check(topper.name().equals("Hannah George") && topper.totalMarks() == 278,
                "Highest-scoring student should be identified by total marks");

        Map<String, List<Student>> departments =
                analytics.groupByDepartment();
        check(departments.size() == 4
                        && departments.get("CSE").size() == 3
                        && departments.get("IT").size() == 3,
                "groupingBy should group students by department");
    }

    private static void verifySortingAndOptional(
            StudentAnalyticsService analytics) {
        List<Student> ranking = analytics.sortByTotalMarksDescending();
        check(ranking.get(0).name().equals("Hannah George")
                        && ranking.get(1).name().equals("Chloe D'Souza"),
                "Comparator should sort by descending total marks");
        check(analytics.findById("S999").isEmpty(),
                "Optional should represent a missing student");
    }

    private static void verifyAsyncReport(
            StudentAnalyticsService analytics) {
        String report = analytics.generatePerformanceReportAsync().join();
        check(report.contains("Department-wise performance report")
                        && report.contains("CSE:")
                        && report.contains("topper(s)=[Chloe D'Souza]"),
                "CompletableFuture should generate a department report");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
