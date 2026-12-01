import java.util.List;

public final class StudentData {
    private StudentData() {
    }

    public static List<Student> students() {
        return List.of(
                new Student(101, "Ava Patel", 92),
                new Student(102, "Noah Kim", 81),
                new Student(103, "Mia Chen", 76),
                new Student(104, "Liam Garcia", 63),
                new Student(105, "Zoe Brown", 48),
                new Student(106, "Ethan Wilson", 55),
                new Student(107, "Isla Davis", 39),
                new Student(108, "Oliver Martin", 100),
                new Student(109, "Amara Singh", 50),
                new Student(110, "Leo Thompson", 67)
        );
    }
}