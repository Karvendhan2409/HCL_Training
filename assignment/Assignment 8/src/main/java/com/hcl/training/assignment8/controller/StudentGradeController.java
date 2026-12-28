package com.hcl.training.assignment8.controller;

import com.hcl.training.assignment8.service.StudentGradeService;
import com.hcl.training.assignment8.service.StudentGradeService.GradeResult;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/students")
public class StudentGradeController {

    private final StudentGradeService studentGradeService;

    public StudentGradeController(StudentGradeService studentGradeService) {
        this.studentGradeService = studentGradeService;
    }

    @PostMapping("/{studentId}/grade")
    public GradeResult calculateGrade(
            @PathVariable Long studentId,
            @Valid @RequestBody GradeRequest request) {
        return studentGradeService.calculateGrade(studentId, request.marks());
    }
}
