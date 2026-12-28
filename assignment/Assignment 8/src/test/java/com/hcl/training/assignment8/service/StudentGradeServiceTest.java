package com.hcl.training.assignment8.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import com.hcl.training.assignment8.model.Student;
import com.hcl.training.assignment8.repository.StudentRepository;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class StudentGradeServiceTest {

    @Mock
    private StudentRepository studentRepository;

    private StudentGradeService service;

    @BeforeEach
    void setUp() {
        service = new StudentGradeService(studentRepository, new GradeCalculator());
    }

    @Test
    void calculatesAndReturnsGradeForStudentFromRepository() {
        when(studentRepository.findById(7L)).thenReturn(Optional.of(new Student(7L, "Asha")));

        StudentGradeService.GradeResult result = service.calculateGrade(7L, 75);

        assertEquals(new StudentGradeService.GradeResult(7L, "Asha", 75, "A"), result);
        verify(studentRepository).findById(7L);
        verifyNoMoreInteractions(studentRepository);
    }

    @Test
    void reportsMissingStudentAndDoesNotContinue() {
        when(studentRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(StudentNotFoundException.class, () -> service.calculateGrade(99L, 75));

        verify(studentRepository).findById(99L);
        verifyNoMoreInteractions(studentRepository);
    }
}
