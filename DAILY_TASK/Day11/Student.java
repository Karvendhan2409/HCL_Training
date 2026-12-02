package Day11;

public final class Student {
    private final int id;
    private final String name;
    private final String email;
    private final double grade;

    public Student(int id, String name, String email, double grade) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name must not be blank");
        }
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Student email must be valid");
        }
        if (!Double.isFinite(grade) || grade < 0 || grade > 100) {
            throw new IllegalArgumentException("Grade must be between 0 and 100");
        }

        this.id = id;
        this.name = name.trim();
        this.email = email.trim();
        this.grade = grade;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getEmail() {
        return email;
    }

    public double getGrade() {
        return grade;
    }

    private static boolean isValidEmail(String email) {
        if (email == null) {
            return false;
        }
        String normalized = email.trim();
        if (normalized.isEmpty()) {
            return false;
        }
        for (int i = 0; i < normalized.length(); i++) {
            if (Character.isWhitespace(normalized.charAt(i))) {
                return false;
            }
        }
        int atIndex = normalized.indexOf('@');
        int dotIndex = normalized.lastIndexOf('.');
        return atIndex > 0
                && atIndex == normalized.lastIndexOf('@')
                && dotIndex > atIndex + 1
                && dotIndex < normalized.length() - 1;
    }

    @Override
    public String toString() {
        return String.format("Student{id=%d, name='%s', email='%s', grade=%.1f}",
                id, name, email, grade);
    }
}
