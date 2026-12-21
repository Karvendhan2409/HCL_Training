package com.hcl.training.students.service;

import com.hcl.training.students.dto.StudentPatchRequest;
import com.hcl.training.students.dto.StudentRequest;
import com.hcl.training.students.dto.StudentResponse;
import com.hcl.training.students.entity.Student;
import com.hcl.training.students.exception.DuplicateStudentEmailException;
import com.hcl.training.students.exception.StudentNotFoundException;
import com.hcl.training.students.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;

@Service
@Transactional
public class StudentService {

    private final StudentRepository studentRepository;

    public StudentService(StudentRepository studentRepository) {
        this.studentRepository = studentRepository;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> findAll() {
        return studentRepository.findAll(Sort.by(Sort.Direction.ASC, "id"))
            .stream()
            .map(StudentService::toResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public StudentResponse findById(Long id) {
        return toResponse(getStudent(id));
    }

    public StudentResponse create(StudentRequest request) {
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, null);
        Student student = new Student(
            normalizeText(request.firstName()),
            normalizeText(request.lastName()),
            email,
            normalizeText(request.course()),
            request.age()
        );
        return toResponse(studentRepository.save(student));
    }

    public StudentResponse replace(Long id, StudentRequest request) {
        Student student = getStudent(id);
        String email = normalizeEmail(request.email());
        ensureEmailAvailable(email, id);
        student.setFirstName(normalizeText(request.firstName()));
        student.setLastName(normalizeText(request.lastName()));
        student.setEmail(email);
        student.setCourse(normalizeText(request.course()));
        student.setAge(request.age());
        return toResponse(studentRepository.save(student));
    }

    public StudentResponse patch(Long id, StudentPatchRequest request) {
        if (!request.hasChanges()) {
            throw new IllegalArgumentException("At least one student field must be provided");
        }

        Student student = getStudent(id);
        if (request.firstName() != null) {
            student.setFirstName(normalizeText(request.firstName()));
        }
        if (request.lastName() != null) {
            student.setLastName(normalizeText(request.lastName()));
        }
        if (request.email() != null) {
            String email = normalizeEmail(request.email());
            ensureEmailAvailable(email, id);
            student.setEmail(email);
        }
        if (request.course() != null) {
            student.setCourse(normalizeText(request.course()));
        }
        if (request.age() != null) {
            student.setAge(request.age());
        }
        return toResponse(studentRepository.save(student));
    }

    public void delete(Long id) {
        studentRepository.delete(getStudent(id));
    }

    private Student getStudent(Long id) {
        return studentRepository.findById(id).orElseThrow(() -> new StudentNotFoundException(id));
    }

    private void ensureEmailAvailable(String email, Long currentStudentId) {
        boolean alreadyUsed = currentStudentId == null
            ? studentRepository.existsByEmailIgnoreCase(email)
            : studentRepository.existsByEmailIgnoreCaseAndIdNot(email, currentStudentId);
        if (alreadyUsed) {
            throw new DuplicateStudentEmailException(email);
        }
    }

    private static String normalizeText(String value) {
        return value.trim();
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static StudentResponse toResponse(Student student) {
        return new StudentResponse(
            student.getId(),
            student.getFirstName(),
            student.getLastName(),
            student.getEmail(),
            student.getCourse(),
            student.getAge()
        );
    }
}
