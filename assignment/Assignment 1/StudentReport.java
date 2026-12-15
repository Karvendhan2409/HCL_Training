import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;

public class StudentReport {
    private static final Predicate<Student> PASSED = student -> student.marks() >= 50;

    public static void main(String[] args) {
        List<Student> students = StudentData.students();
        Function<Student, String> toDisplayString = student ->
                "ID: %d | Name: %s | Marks: %d".formatted(
                        student.id(), student.name(), student.marks());
        Consumer<String> printLine = System.out::println;

        System.out.println("Students scoring 50 or above:");
        students.stream()
                .filter(PASSED)
                .map(toDisplayString)
                .forEach(printLine);
    }
}