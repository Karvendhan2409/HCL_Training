package Day11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

public class StudentService {
    private final Map<Integer, Student> studentsById = new HashMap<>();

    public void registerStudent(Student student) {
        Objects.requireNonNull(student, "Student must not be null");
        Student existing = studentsById.putIfAbsent(student.getId(), student);
        if (existing != null) {
            throw new IllegalArgumentException(
                    "A student with ID " + student.getId() + " is already registered");
        }
    }

    public Optional<Student> findById(int id) {
        validateId(id);
        return Optional.ofNullable(studentsById.get(id));
    }

    public boolean removeStudent(int id) {
        validateId(id);
        return studentsById.remove(id) != null;
    }

    public List<Student> getAllStudents() {
        List<Student> snapshot = new ArrayList<>(studentsById.values());
        snapshot.sort((first, second) -> Integer.compare(first.getId(), second.getId()));
        return Collections.unmodifiableList(snapshot);
    }

    private static void validateId(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Student ID must be positive");
        }
    }
}
