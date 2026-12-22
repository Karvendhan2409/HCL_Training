package com.hcl.training.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class SecurityFlowIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Test
    void allowsPublicEndpointWithoutToken() throws Exception {
        mockMvc.perform(get("/api/public/info"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("This endpoint is public"));
    }

    @Test
    void studentCanAccessProfileButNotAdminReports() throws Exception {
        String token = login("student", "student-test-7");

        mockMvc.perform(get("/api/student/profile").header("Authorization", bearer(token)))
            .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/reports").header("Authorization", bearer(token)))
            .andExpect(status().isForbidden());
    }

    @Test
    void adminCanAccessBothProtectedEndpoints() throws Exception {
        String token = login("admin", "admin-test-7");

        mockMvc.perform(get("/api/student/profile").header("Authorization", bearer(token)))
            .andExpect(status().isOk());
        mockMvc.perform(get("/api/admin/reports").header("Authorization", bearer(token)))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.message").value("Administrator report"));
    }

    @Test
    void rejectsMissingAndInvalidLoginCredentials() throws Exception {
        mockMvc.perform(get("/api/student/profile"))
            .andExpect(status().isUnauthorized());
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":" ","password":""}
                    """))
            .andExpect(status().isBadRequest());
        mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"username":"student","password":"wrong"}
                    """))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void rejectsTamperedAndExpiredJwtTokens() throws Exception {
        String validToken = login("student", "student-test-7");
        char lastCharacter = validToken.charAt(validToken.length() - 1);
        String tamperedToken = validToken.substring(0, validToken.length() - 1)
            + (lastCharacter == 'a' ? 'b' : 'a');

        mockMvc.perform(get("/api/student/profile").header("Authorization", bearer(tamperedToken)))
            .andExpect(status().isUnauthorized());

        Instant now = Instant.now();
        String expiredToken = jwtEncoder.encode(JwtEncoderParameters.from(
            JwsHeader.with(MacAlgorithm.HS256).build(),
            JwtClaimsSet.builder()
                .issuer("assignment7-test-api")
                .subject("student")
                .issuedAt(now.minusSeconds(120))
                .expiresAt(now.minusSeconds(60))
                .claim("roles", List.of("STUDENT"))
                .build())).getTokenValue();
        mockMvc.perform(get("/api/student/profile").header("Authorization", bearer(expiredToken)))
            .andExpect(status().isUnauthorized());
    }

    private String login(String username, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new LoginPayload(username, password))))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.tokenType").value("Bearer"))
            .andExpect(jsonPath("$.expiresInSeconds").value(900))
            .andReturn();
        JsonNode response = objectMapper.readTree(result.getResponse().getContentAsString());
        return response.get("accessToken").asText();
    }

    private String bearer(String token) {
        return "Bearer " + token;
    }

    private record LoginPayload(String username, String password) {
    }
}
