package Day11;

public class PromptReviewDrill {
    public static void main(String[] args) {
        VaguePromptStudent vagueStudent = new VaguePromptStudent();
        vagueStudent.name = "Asha Rao";
        vagueStudent.age = 20;

        Student specificStudent = new Student(
                1001, "Asha Rao", "asha@example.com", 91.5);

        System.out.println("Vague-prompt output: "
                + vagueStudent.name + ", age " + vagueStudent.age);
        System.out.println("Specific-prompt output: " + specificStudent);

        StudentService service = new StudentService();
        service.registerStudent(specificStudent);
        verifyServiceReviewFixes(service, specificStudent);
        System.out.println("StudentService review checks passed.");
    }

    private static void verifyServiceReviewFixes(
            StudentService service, Student registeredStudent) {
        if (!service.findById(registeredStudent.getId()).isPresent()) {
            throw new AssertionError("Registered student was not found");
        }
        Student trimmed = new Student(
                1003, "  Ravi Kumar  ", " ravi@example.com ", 88);
        if (!"Ravi Kumar".equals(trimmed.getName())
                || !"ravi@example.com".equals(trimmed.getEmail())) {
            throw new AssertionError("Accepted name and email values must be trimmed");
        }

        expectFailure(IllegalArgumentException.class,
                () -> service.registerStudent(registeredStudent),
                "Duplicate IDs must be rejected");
        expectFailure(IllegalArgumentException.class,
                () -> service.findById(0),
                "Invalid lookup IDs must be rejected");
        expectFailure(NullPointerException.class,
                () -> service.registerStudent(null),
                "Null students must be rejected");
        expectFailure(IllegalArgumentException.class,
                () -> new Student(0, "Invalid", "invalid@example.com", 50),
                "Invalid IDs must be rejected");
        expectFailure(IllegalArgumentException.class,
                () -> new Student(1002, "  ", "invalid@example.com", 50),
                "Blank names must be rejected");
        expectFailure(IllegalArgumentException.class,
                () -> new Student(1002, "Invalid", "not-an-email", 50),
                "Invalid email addresses must be rejected");
        expectFailure(IllegalArgumentException.class,
                () -> new Student(1002, "Invalid", "invalid@example.com", 101),
                "Out-of-range grades must be rejected");
        expectFailure(UnsupportedOperationException.class,
                () -> service.getAllStudents().clear(),
                "Student list snapshots must not be mutable");
    }

    private static void expectFailure(
            Class<? extends RuntimeException> expectedType,
            Runnable operation,
            String message) {
        try {
            operation.run();
        } catch (RuntimeException exception) {
            if (expectedType.isInstance(exception)) {
                return;
            }
            throw new AssertionError(message + ": unexpected exception", exception);
        }
        throw new AssertionError(message + ": no exception was thrown");
    }
}
