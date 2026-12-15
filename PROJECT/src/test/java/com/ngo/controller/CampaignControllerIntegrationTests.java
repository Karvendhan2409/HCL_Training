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

import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class CampaignControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private VolunteerRepository volunteerRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String coordinatorToken;
    private String volunteerToken;

    @BeforeEach
    void setUp() {
        eventRegistrationRepository.deleteAll();
        eventRepository.deleteAll();
        donationRepository.deleteAll();
        campaignRepository.deleteAll();
        volunteerRepository.deleteAll();
        skillRepository.deleteAll();
        userRepository.deleteAll();

        User coordinator = userRepository.save(new User(
            "Campaign Coordinator",
            "campaign-coordinator@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.NGO_COORDINATOR
        ));
        User volunteer = userRepository.save(new User(
            "Campaign Volunteer",
            "campaign-volunteer@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.VOLUNTEER
        ));
        coordinatorToken = bearerToken(coordinator);
        volunteerToken = bearerToken(volunteer);
    }

    @Test
    void coordinatorCreatesAndActivatesCampaign() throws Exception {
        mockMvc.perform(post("/api/campaigns")
                .header("Authorization", coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Winter Relief",
                      "description": "Support winter supplies",
                      "targetAmount": 5000,
                      "startDate": "%s",
                      "endDate": "%s"
                    }
                    """.formatted(
                        LocalDate.now(),
                        LocalDate.now().plusDays(30)
                    )))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("DRAFT"))
            .andExpect(jsonPath("$.createdByName").value("Campaign Coordinator"));

        Long campaignId = campaignRepository.findAll().getFirst().getId();

        mockMvc.perform(patch("/api/campaigns/{id}/status", campaignId)
                .header("Authorization", coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "status": "ACTIVE"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("ACTIVE"));
    }

    @Test
    void listsCampaignsWithPagination() throws Exception {
        mockMvc.perform(get("/api/campaigns?page=0&size=5&sort=startDate,asc")
                .header("Authorization", volunteerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void rejectsVolunteerCampaignCreation() throws Exception {
        mockMvc.perform(post("/api/campaigns")
                .header("Authorization", volunteerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Unauthorized Campaign",
                      "targetAmount": 1000,
                      "startDate": "%s",
                      "endDate": "%s"
                    }
                    """.formatted(
                        LocalDate.now(),
                        LocalDate.now().plusDays(30)
                    )))
            .andExpect(status().isForbidden());
    }

    @Test
    void rejectsInvalidCampaignDates() throws Exception {
        mockMvc.perform(post("/api/campaigns")
                .header("Authorization", coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "title": "Invalid Campaign",
                      "targetAmount": 1000,
                      "startDate": "%s",
                      "endDate": "%s"
                    }
                    """.formatted(
                        LocalDate.now().plusDays(10),
                        LocalDate.now().plusDays(5)
                    )))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(
                "End date cannot be before start date"
            ));
    }

    private String bearerToken(User user) {
        return "Bearer " + jwtService.generateToken(user.getEmail(), user.getRole());
    }
}
