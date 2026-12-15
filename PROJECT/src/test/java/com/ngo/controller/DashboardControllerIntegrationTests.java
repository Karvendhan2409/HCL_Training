package com.ngo.controller;

import com.ngo.model.Campaign;
import com.ngo.model.CampaignStatus;
import com.ngo.model.Donation;
import com.ngo.model.DonationStatus;
import com.ngo.model.Event;
import com.ngo.model.EventStatus;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.model.VolunteerApplicationStatus;
import com.ngo.model.VolunteerProfile;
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
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DashboardControllerIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EventRegistrationRepository registrationRepository;

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private DonationRepository donationRepository;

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

    private String adminToken;
    private String volunteerToken;

    @BeforeEach
    void setUp() {
        registrationRepository.deleteAll();
        eventRepository.deleteAll();
        donationRepository.deleteAll();
        campaignRepository.deleteAll();
        volunteerRepository.deleteAll();
        skillRepository.deleteAll();
        userRepository.deleteAll();

        User admin = userRepository.save(new User(
            "Dashboard Admin",
            "dashboard-admin@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.ADMIN
        ));
        User donor = userRepository.save(new User(
            "Dashboard Donor",
            "dashboard-donor@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.DONOR
        ));
        User volunteer = userRepository.save(new User(
            "Dashboard Volunteer",
            "dashboard-volunteer@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.VOLUNTEER
        ));

        Campaign campaign = campaignRepository.save(new Campaign(
            "Dashboard Campaign",
            "Description",
            BigDecimal.valueOf(10000),
            LocalDate.now(),
            LocalDate.now().plusDays(30),
            CampaignStatus.ACTIVE,
            admin
        ));
        donationRepository.save(new Donation(
            donor,
            campaign,
            BigDecimal.valueOf(250),
            DonationStatus.CONFIRMED,
            LocalDateTime.now()
        ));
        volunteerRepository.save(new VolunteerProfile(
            volunteer,
            null,
            null,
            null,
            VolunteerApplicationStatus.APPROVED
        ));
        eventRepository.save(new Event(
            "Upcoming Event",
            "Description",
            "Location",
            LocalDateTime.now().plusDays(5),
            10,
            EventStatus.OPEN,
            admin
        ));
        eventRepository.save(new Event(
            "Completed Event",
            "Description",
            "Location",
            LocalDateTime.now().minusDays(5),
            10,
            EventStatus.COMPLETED,
            admin
        ));

        adminToken = bearerToken(admin);
        volunteerToken = bearerToken(volunteer);
    }

    @Test
    void returnsDashboardSummaryForAdmin() throws Exception {
        mockMvc.perform(get("/api/dashboard")
                .header("Authorization", adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.confirmedDonationTotal").value(250))
            .andExpect(jsonPath("$.confirmedDonationCount").value(1))
            .andExpect(jsonPath("$.averageDonationAmount").value(250))
            .andExpect(jsonPath("$.approvedVolunteerCount").value(1))
            .andExpect(jsonPath("$.upcomingEventCount").value(1))
            .andExpect(jsonPath("$.completedEventCount").value(1));
    }

    @Test
    void returnsMonthlyReport() throws Exception {
        int currentYear = LocalDateTime.now().getYear();

        mockMvc.perform(get("/api/dashboard/donations/monthly?year={year}", currentYear)
                .header("Authorization", adminToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].year").value(currentYear))
            .andExpect(jsonPath("$[0].month").value(LocalDateTime.now().getMonthValue()))
            .andExpect(jsonPath("$[0].totalAmount").value(250))
            .andExpect(jsonPath("$[0].donationCount").value(1));
    }

    @Test
    void rejectsVolunteerDashboardAccess() throws Exception {
        mockMvc.perform(get("/api/dashboard")
                .header("Authorization", volunteerToken))
            .andExpect(status().isForbidden());
    }

    private String bearerToken(User user) {
        return "Bearer " + jwtService.generateToken(user.getEmail(), user.getRole());
    }
}
