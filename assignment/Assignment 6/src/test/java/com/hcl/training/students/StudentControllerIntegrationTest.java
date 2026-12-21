package com.hcl.training.students;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hcl.training.students.repository.StudentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class StudentControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private StudentRepository studentRepository;

    @BeforeEach
    void clearStudents() {
        studentRepository.deleteAll();
    }

    @Test
    void supportsStudentCrudAndPartialUpdates() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Ada",
                      "lastName": "Lovelace",
                      "email": "ada@example.com",
                      "course": "Mathematics",
                      "age": 20
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", containsString("/api/students/")))
            .andExpect(jsonPath("$.firstName").value("Ada"))
            .andReturn();

        JsonNode created = objectMapper.readTree(createResult.getResponse().getContentAsString());
        long id = created.get("id").asLong();

        mockMvc.perform(get("/api/students"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(id));
        mockMvc.perform(get("/api/students/{id}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.email").value("ada@example.com"));

        mockMvc.perform(put("/api/students/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Ada",
                      "lastName": "Byron",
                      "email": "ada@example.com",
                      "course": "Computer Science",
                      "age": 21
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.lastName").value("Byron"))
            .andExpect(jsonPath("$.age").value(21));

        mockMvc.perform(patch("/api/students/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"course": "Software Engineering"}
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.course").value("Software Engineering"))
            .andExpect(jsonPath("$.lastName").value("Byron"));

        mockMvc.perform(delete("/api/students/{id}", id))
            .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/students/{id}", id))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void rejectsInvalidInputWithFieldDetails() throws Exception {
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "",
                      "lastName": "Lovelace",
                      "email": "not-an-email",
                      "course": "Mathematics",
                      "age": 0
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.fieldErrors.firstName").exists())
            .andExpect(jsonPath("$.fieldErrors.email").exists())
            .andExpect(jsonPath("$.fieldErrors.age").exists());
    }

    @Test
    void rejectsDuplicateEmailsAndEmptyPatches() throws Exception {
        String request = """
            {
              "firstName": "Ada",
              "lastName": "Lovelace",
              "email": "ada@example.com",
              "course": "Mathematics",
              "age": 20
            }
            """;
        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/students")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request.replace("Ada", "Grace")))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.status").value(409));

        long id = studentRepository.findAll().get(0).getId();
        mockMvc.perform(patch("/api/students/{id}", id)
                .contentType(MediaType.APPLICATION_JSON)
                .content("{}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("At least one student field must be provided"));
    }

    @Test
    void publishesOpenApiSpecification() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.info.title").value("Student Records API"));
    }
}
