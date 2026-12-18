package com.ngo.controller;

import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.repository.CampaignRepository;
import com.ngo.repository.DonationRepository;
import com.ngo.repository.EventRegistrationRepository;
import com.ngo.repository.EventRepository;
import com.ngo.repository.SkillRepository;
import com.ngo.repository.UserRepository;
import com.ngo.repository.VolunteerRepository;
import com.ngo.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class VolunteerControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private VolunteerRepository volunteerRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String volunteerToken;
    private String adminToken;

    @BeforeEach
    void setUp() {
        eventRegistrationRepository.deleteAll();
        eventRepository.deleteAll();
        donationRepository.deleteAll();
        campaignRepository.deleteAll();
        volunteerRepository.deleteAll();
        skillRepository.deleteAll();
        userRepository.deleteAll();

        User volunteer = userRepository.save(new User(
            "Integration Volunteer",
            "integration-volunteer@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.VOLUNTEER
        ));
        User admin = userRepository.save(new User(
            "Integration Admin",
            "integration-admin@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.ADMIN
        ));
        volunteerToken = bearerToken(volunteer);
        adminToken = bearerToken(admin);
    }

    @Test
    void createsProfileAndReturnsPendingApplication() throws Exception {
        mockMvc.perform(post("/api/volunteers/me")
                .header("Authorization", volunteerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "skillsSummary": "Community outreach",
                      "interests": "Education",
                      "availability": "Weekends",
                      "skills": ["First Aid", "Communication"]
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.approvalStatus").value("PENDING"))
            .andExpect(jsonPath("$.skills").isArray())
            .andExpect(jsonPath("$.email").value("integration-volunteer@example.com"));

        mockMvc.perform(get("/api/volunteers/me")
                .header("Authorization", volunteerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.approvalStatus").value("PENDING"));
    }

    @Test
    void rejectsDuplicateProfileApplication() throws Exception {
        String requestBody = """
            {
              "skillsSummary": "Community outreach",
              "interests": "Education",
              "availability": "Weekends",
              "skills": ["First Aid"]
            }
            """;

        mockMvc.perform(post("/api/volunteers/me")
                .header("Authorization", volunteerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/volunteers/me")
                .header("Authorization", volunteerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
            .andExpect(status().isConflict());
    }

    @Test
    void adminApprovesPendingProfile() throws Exception {
        mockMvc.perform(post("/api/volunteers/me")
                .header("Authorization", volunteerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "skillsSummary": "Community outreach",
                      "interests": "Education",
                      "availability": "Weekends",
                      "skills": ["First Aid"]
                    }
                    """))
            .andExpect(status().isCreated());

        Long userId = userRepository.findByEmail(
            "integration-volunteer@example.com"
        ).orElseThrow().getId();
        Long profileId = volunteerRepository.findByUserId(userId).orElseThrow().getId();

        mockMvc.perform(patch("/api/volunteers/{id}/approval", profileId)
                .header("Authorization", adminToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "status": "APPROVED"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.approvalStatus").value("APPROVED"))
            .andExpect(jsonPath("$.approvedByName").value("Integration Admin"));
    }

    @Test
    void rejectsInvalidSkillInput() throws Exception {
        mockMvc.perform(post("/api/volunteers/me")
                .header("Authorization", volunteerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "skillsSummary": "Community outreach",
                      "interests": "Education",
                      "availability": "Weekends",
                      "skills": [" "]
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors").isMap())
            .andExpect(jsonPath("$.fieldErrors").isNotEmpty());
    }

    private String bearerToken(User user) {
        return "Bearer " + jwtService.generateToken(user.getEmail(), user.getRole());
    }
}
