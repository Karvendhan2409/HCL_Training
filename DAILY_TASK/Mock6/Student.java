package Mock6;

import java.util.List;

public record Student(
        String studentId,
        String name,
        String department,
        int semester,
        List<Integer> marks) {

    public Student {
        studentId = requireText(studentId, "Student ID");
        name = requireText(name, "Student name");
        department = requireText(department, "Department");
        if (semester < 1 || semester > 8) {
            throw new IllegalArgumentException("Semester must be between 1 and 8");
        }
        if (marks == null || marks.size() != 3) {
            throw new IllegalArgumentException("A student must have exactly three marks");
        }
        marks.forEach(mark -> {
            if (mark == null || mark < 0 || mark > 100) {
                throw new IllegalArgumentException("Marks must be between 0 and 100");
            }
        });
        marks = List.copyOf(marks);
    }

    public int totalMarks() {
        return marks.stream().mapToInt(Integer::intValue).sum();
    }

    public double percentage() {
        return totalMarks() / 3.0;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.strip();
    }
}
