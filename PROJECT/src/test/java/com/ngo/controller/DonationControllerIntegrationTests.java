package com.ngo.controller;

import com.ngo.model.Campaign;
import com.ngo.model.CampaignStatus;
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

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DonationControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CampaignRepository campaignRepository;

    @Autowired
    private DonationRepository donationRepository;

    @Autowired
    private EventRegistrationRepository eventRegistrationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private VolunteerRepository volunteerRepository;

    @Autowired
    private SkillRepository skillRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtService jwtService;

    private String donorToken;
    private String adminToken;
    private String volunteerToken;
    private Long campaignId;

    @BeforeEach
    void setUp() {
        eventRegistrationRepository.deleteAll();
        eventRepository.deleteAll();
        donationRepository.deleteAll();
        campaignRepository.deleteAll();
        volunteerRepository.deleteAll();
        skillRepository.deleteAll();
        userRepository.deleteAll();

        User donor = userRepository.save(new User(
            "Donation Donor",
            "donation-donor@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.DONOR
        ));
        User admin = userRepository.save(new User(
            "Donation Admin",
            "donation-admin@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.ADMIN
        ));
        User volunteer = userRepository.save(new User(
            "Donation Volunteer",
            "donation-volunteer@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.VOLUNTEER
        ));

        campaignId = campaignRepository.save(new Campaign(
            "Donation Campaign",
            "Test campaign",
            BigDecimal.valueOf(10000),
            LocalDate.now(),
            LocalDate.now().plusDays(30),
            CampaignStatus.ACTIVE,
            admin
        )).getId();

        donorToken = bearerToken(donor);
        adminToken = bearerToken(admin);
        volunteerToken = bearerToken(volunteer);
    }

    @Test
    void donorCreatesDonationAndViewsPersonalHistory() throws Exception {
        mockMvc.perform(post("/api/donations")
                .header("Authorization", donorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "amount": 250.50,
                      "campaignId": %d
                    }
                    """.formatted(campaignId)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.amount").value(250.50))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.donorName").value("Donation Donor"))
            .andExpect(jsonPath("$.campaignTitle").value("Donation Campaign"));

        mockMvc.perform(get("/api/donations/my?page=0&size=5&sort=donatedAt,desc")
                .header("Authorization", donorToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].donorName").value("Donation Donor"))
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(5));
    }

    @Test
    void adminViewsPaginatedDonations() throws Exception {
        mockMvc.perform(get("/api/donations?page=0&size=10")
                .header("Authorization", adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.page").value(0))
            .andExpect(jsonPath("$.size").value(10));
    }

    @Test
    void rejectsInvalidAmount() throws Exception {
        mockMvc.perform(post("/api/donations")
                .header("Authorization", donorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "amount": 0,
                      "campaignId": %d
                    }
                    """.formatted(campaignId)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.fieldErrors.amount").exists());
    }

    @Test
    void rejectsVolunteerDonationCreation() throws Exception {
        mockMvc.perform(post("/api/donations")
                .header("Authorization", volunteerToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "amount": 100,
                      "campaignId": %d
                    }
                    """.formatted(campaignId)))
            .andExpect(status().isForbidden());
    }

    private String bearerToken(User user) {
        return "Bearer " + jwtService.generateToken(user.getEmail(), user.getRole());
    }
}
