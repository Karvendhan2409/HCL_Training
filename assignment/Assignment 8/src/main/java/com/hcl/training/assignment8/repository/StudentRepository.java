package com.hcl.training.assignment8.repository;

import com.hcl.training.assignment8.model.Student;
import java.util.Optional;

public interface StudentRepository {

    Optional<Student> findById(Long id);
}
