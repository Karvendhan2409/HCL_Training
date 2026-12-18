package com.ngo.controller;

import com.ngo.model.AttendanceStatus;
import com.ngo.model.Event;
import com.ngo.model.EventRegistration;
import com.ngo.model.EventStatus;
import com.ngo.model.RegistrationStatus;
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
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EventControllerIntegrationTests {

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

    private String coordinatorToken;
    private String volunteerToken;
    private Long eventId;

    @BeforeEach
    void setUp() {
        registrationRepository.deleteAll();
        eventRepository.deleteAll();
        donationRepository.deleteAll();
        campaignRepository.deleteAll();
        volunteerRepository.deleteAll();
        skillRepository.deleteAll();
        userRepository.deleteAll();

        User coordinator = userRepository.save(new User(
            "Event Coordinator",
            "event-coordinator@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.NGO_COORDINATOR
        ));
        User volunteer = userRepository.save(new User(
            "Event Volunteer",
            "event-volunteer@example.com",
            passwordEncoder.encode("Password1"),
            UserRole.VOLUNTEER
        ));
        VolunteerProfile profile = volunteerRepository.save(new VolunteerProfile(
            volunteer,
            "Event support",
            "Community",
            "Weekends",
            VolunteerApplicationStatus.APPROVED
        ));
        eventId = eventRepository.save(new Event(
            "Community Cleanup",
            "Cleanup event",
            "Central Park",
            LocalDateTime.now().plusDays(10),
            2,
            EventStatus.OPEN,
            coordinator
        )).getId();

        coordinatorToken = bearerToken(coordinator);
        volunteerToken = bearerToken(volunteer);
    }

    @Test
    void registersVolunteerAndShowsHistory() throws Exception {
        mockMvc.perform(post("/api/events/{id}/register", eventId)
                .header("Authorization", volunteerToken))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.attendance").value("NOT_RECORDED"))
            .andExpect(jsonPath("$.volunteerName").value("Event Volunteer"));

        mockMvc.perform(get("/api/events/registrations/my")
                .header("Authorization", volunteerToken))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].eventTitle").value("Community Cleanup"))
            .andExpect(jsonPath("$.content[0].status").value("PENDING"));
    }

    @Test
    void rejectsDuplicateRegistration() throws Exception {
        mockMvc.perform(post("/api/events/{id}/register", eventId)
                .header("Authorization", volunteerToken))
            .andExpect(status().isCreated());

        mockMvc.perform(post("/api/events/{id}/register", eventId)
                .header("Authorization", volunteerToken))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(
                "Volunteer is already registered for this event"
            ));
    }

    @Test
    void coordinatorApprovesRegistrationAndRecordsAttendance() throws Exception {
        mockMvc.perform(post("/api/events/{id}/register", eventId)
                .header("Authorization", volunteerToken))
            .andExpect(status().isCreated());

        EventRegistration registration = registrationRepository.findAll().getFirst();

        mockMvc.perform(patch(
                "/api/events/{eventId}/registrations/{registrationId}/status",
                eventId,
                registration.getId()
            )
                .header("Authorization", coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "status": "APPROVED"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("APPROVED"))
            .andExpect(jsonPath("$.reviewedByName").value("Event Coordinator"));

        mockMvc.perform(patch(
                "/api/events/{eventId}/registrations/{registrationId}/attendance",
                eventId,
                registration.getId()
            )
                .header("Authorization", coordinatorToken)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "status": "PRESENT"
                    }
                    """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.attendance").value("PRESENT"));
    }

    @Test
    void rejectsRegistrationForUnapprovedVolunteer() throws Exception {
        VolunteerProfile profile = volunteerRepository.findAll().getFirst();
        profile.setApprovalStatus(VolunteerApplicationStatus.PENDING);
        volunteerRepository.save(profile);

        mockMvc.perform(post("/api/events/{id}/register", eventId)
                .header("Authorization", volunteerToken))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.message").value(
                "Volunteer application is not approved"
            ));
    }

    private String bearerToken(User user) {
        return "Bearer " + jwtService.generateToken(user.getEmail(), user.getRole());
    }
}
