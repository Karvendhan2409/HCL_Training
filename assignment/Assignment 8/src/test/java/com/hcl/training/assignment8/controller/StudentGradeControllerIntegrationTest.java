package com.hcl.training.assignment8.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hcl.training.assignment8.Assignment8Application;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(classes = Assignment8Application.class)
@AutoConfigureMockMvc
class StudentGradeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsCalculatedGradeForKnownStudent() throws Exception {
        mockMvc.perform(post("/api/students/{studentId}/grade", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"marks": 75}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.studentId").value(1))
                .andExpect(jsonPath("$.studentName").value("Asha"))
                .andExpect(jsonPath("$.marks").value(75))
                .andExpect(jsonPath("$.grade").value("A"));
    }

    @Test
    void rejectsMarksOutsideTheValidRange() throws Exception {
        mockMvc.perform(post("/api/students/{studentId}/grade", 1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"marks": 101}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void returnsNotFoundForUnknownStudent() throws Exception {
        mockMvc.perform(post("/api/students/{studentId}/grade", 99)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"marks": 75}
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found: 99"));
    }
}
