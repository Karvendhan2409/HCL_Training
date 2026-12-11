package Mock6;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public final class StudentAnalyticsService {
    private final List<Student> students;

    public StudentAnalyticsService(List<Student> students) {
        if (students == null) {
            throw new IllegalArgumentException("Students must not be null");
        }
        this.students = List.copyOf(students);
    }

    public List<Student> allStudents() {
        return students;
    }

    public List<Student> studentsWithPercentageAbove(double minimumPercentage) {
        Predicate<Student> meetsMinimum = student ->
                student.percentage() > minimumPercentage;
        return students.stream()
                .filter(meetsMinimum)
                .toList();
    }

    public double averageMarks() {
        return students.stream()
                .flatMap(student -> student.marks().stream())
                .mapToDouble(Integer::doubleValue)
                .average()
                .orElse(0.0);
    }

    public Optional<Student> highestScoringStudent() {
        return students.stream()
                .max(Comparator.comparingInt(Student::totalMarks));
    }

    public Map<String, List<Student>> groupByDepartment() {
        return students.stream()
                .collect(Collectors.groupingBy(
                        Student::department,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                List::copyOf)))
                .entrySet()
                .stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue));
    }

    public List<Student> sortByTotalMarksDescending() {
        return students.stream()
                .sorted(Comparator.comparingInt(Student::totalMarks).reversed()
                        .thenComparing(Student::name))
                .toList();
    }

    public Optional<Student> findById(String studentId) {
        return students.stream()
                .filter(student -> student.studentId().equals(studentId))
                .findFirst();
    }

    public Map<String, DepartmentPerformance> departmentPerformanceReport() {
        return groupByDepartment().entrySet().stream()
                .collect(Collectors.toUnmodifiableMap(
                        Map.Entry::getKey,
                        entry -> departmentPerformance(entry.getValue())));
    }

    public CompletableFuture<String> generatePerformanceReportAsync() {
        return CompletableFuture.supplyAsync(this::generatePerformanceReport);
    }

    public String generatePerformanceReport() {
        StringBuilder report = new StringBuilder(
                "Department-wise performance report\n");
        departmentPerformanceReport().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> report.append("- ")
                        .append(entry.getKey())
                        .append(": ")
                        .append(entry.getValue())
                        .append('\n'));
        return report.toString().strip();
    }

    private DepartmentPerformance departmentPerformance(List<Student> departmentStudents) {
        double averagePercentage = departmentStudents.stream()
                .mapToDouble(Student::percentage)
                .average()
                .orElse(0.0);
        int topperTotal = departmentStudents.stream()
                .mapToInt(Student::totalMarks)
                .max()
                .orElse(0);
        List<String> toppers = departmentStudents.stream()
                .filter(student -> student.totalMarks() == topperTotal)
                .map(Student::name)
                .sorted()
                .toList();
        return new DepartmentPerformance(
                departmentStudents.size(),
                averagePercentage,
                toppers);
    }

    public record DepartmentPerformance(
            int studentCount,
            double averagePercentage,
            List<String> toppers) {
        public DepartmentPerformance {
            if (studentCount < 0) {
                throw new IllegalArgumentException("Student count cannot be negative");
            }
            if (!Double.isFinite(averagePercentage)
                    || averagePercentage < 0 || averagePercentage > 100) {
                throw new IllegalArgumentException(
                        "Average percentage must be between 0 and 100");
            }
            toppers = List.copyOf(toppers);
        }

        @Override
        public String toString() {
            return "students=%d, average=%.2f%%, topper(s)=%s"
                    .formatted(studentCount, averagePercentage, toppers);
        }
    }
}
