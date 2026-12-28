package com.hcl.training.assignment8.service;

import com.hcl.training.assignment8.model.Student;
import com.hcl.training.assignment8.repository.StudentRepository;
import org.springframework.stereotype.Service;

@Service
public class StudentGradeService {

    private final StudentRepository studentRepository;
    private final GradeCalculator gradeCalculator;

    public StudentGradeService(StudentRepository studentRepository, GradeCalculator gradeCalculator) {
        this.studentRepository = studentRepository;
        this.gradeCalculator = gradeCalculator;
    }

    public GradeResult calculateGrade(Long studentId, int marks) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new StudentNotFoundException(studentId));
        return new GradeResult(student.id(), student.name(), marks, gradeCalculator.calculateGrade(marks));
    }

    public record GradeResult(Long studentId, String studentName, int marks, String grade) {
    }
}
