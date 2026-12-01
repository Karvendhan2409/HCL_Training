import java.util.IntSummaryStatistics;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class StudentReport {
    private static final Predicate<Student> PASSED = student -> student.marks() >= 50;

    public static void main(String[] args) {
        List<Student> students = StudentData.students();
        Function<Student, String> toDisplayString = student ->
                "ID: %d | Name: %s | Marks: %d | Grade: %s".formatted(
                        student.id(), student.name(), student.marks(), student.grade());
        Consumer<String> printLine = System.out::println;

        System.out.println("=== Passed Students ===");
        students.stream()
                .filter(PASSED)
                .map(toDisplayString)
                .forEach(printLine);

        long passedCount = students.stream()
                .filter(PASSED)
                .count();
        IntSummaryStatistics markStatistics = students.stream()
                .mapToInt(Student::marks)
                .summaryStatistics();

        String report = """
                STUDENT PERFORMANCE REPORT
                --------------------------
                Total students: %d
                Passed students (50+): %d
                Highest mark: %d
                Average mark: %.2f
                """.formatted(
                students.size(),
                passedCount,
                markStatistics.getMax(),
                markStatistics.getAverage());
        System.out.println(report);

        int searchedId = 999;
        Optional<Student> searchResult = findStudentById(students, searchedId);
        System.out.println("=== Student Search ===");
        searchResult.map(toDisplayString)
                .ifPresentOrElse(printLine, () ->
                        System.out.println("No student found with ID " + searchedId + "."));
    }

    private static Optional<Student> findStudentById(List<Student> students, int id) {
        return students.stream()
                .filter(student -> student.id() == id)
                .findFirst();
    }
}