package com.ngo.service;

import com.ngo.dto.response.EventRegistrationResponse;
import com.ngo.exception.BusinessRuleException;
import com.ngo.exception.DuplicateResourceException;
import com.ngo.model.AttendanceStatus;
import com.ngo.model.Event;
import com.ngo.model.EventRegistration;
import com.ngo.model.EventStatus;
import com.ngo.model.RegistrationStatus;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.model.VolunteerApplicationStatus;
import com.ngo.model.VolunteerProfile;
import com.ngo.repository.EventRegistrationRepository;
import com.ngo.repository.EventRepository;
import com.ngo.repository.UserRepository;
import com.ngo.repository.VolunteerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private EventRegistrationRepository registrationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private VolunteerRepository volunteerRepository;

    private EventServiceImpl eventService;
    private Event event;
    private User volunteer;
    private VolunteerProfile volunteerProfile;

    @BeforeEach
    void setUp() {
        eventService = new EventServiceImpl(
            eventRepository,
            registrationRepository,
            userRepository,
            volunteerRepository,
            new EventMapper()
        );

        User coordinator = new User(
            "Coordinator",
            "coordinator@example.com",
            "hash",
            UserRole.NGO_COORDINATOR
        );
        ReflectionTestUtils.setField(coordinator, "id", 1L);

        event = new Event(
            "Community Event",
            "Description",
            "Community Hall",
            LocalDateTime.now().plusDays(10),
            1,
            EventStatus.OPEN,
            coordinator
        );
        ReflectionTestUtils.setField(event, "id", 10L);

        volunteer = new User(
            "Volunteer",
            "volunteer@example.com",
            "hash",
            UserRole.VOLUNTEER
        );
        ReflectionTestUtils.setField(volunteer, "id", 2L);
        volunteerProfile = new VolunteerProfile(
            volunteer,
            null,
            null,
            null,
            VolunteerApplicationStatus.APPROVED
        );
        ReflectionTestUtils.setField(volunteerProfile, "id", 20L);
    }

    @Test
    void registersApprovedVolunteerAndFillsCapacity() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(event));
        when(userRepository.findByEmail("volunteer@example.com")).thenReturn(Optional.of(volunteer));
        when(volunteerRepository.findByUserId(2L))
            .thenReturn(Optional.of(volunteerProfile));
        when(registrationRepository.existsByEventIdAndVolunteerProfileId(10L, 20L))
            .thenReturn(false);
        when(registrationRepository.countByEventIdAndRegistrationStatusIn(
            10L,
            List.of(RegistrationStatus.PENDING, RegistrationStatus.APPROVED)
        )).thenReturn(0L);
        when(registrationRepository.save(any(EventRegistration.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        EventRegistrationResponse response = eventService.register(
            10L,
            authentication("volunteer@example.com", UserRole.VOLUNTEER)
        );

        assertThat(response.status()).isEqualTo(RegistrationStatus.PENDING);
        assertThat(response.attendance()).isEqualTo(AttendanceStatus.NOT_RECORDED);
        assertThat(event.getStatus()).isEqualTo(EventStatus.FULL);
    }

    @Test
    void rejectsDuplicateRegistration() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(event));
        when(userRepository.findByEmail("volunteer@example.com")).thenReturn(Optional.of(volunteer));
        when(volunteerRepository.findByUserId(2L))
            .thenReturn(Optional.of(volunteerProfile));
        when(registrationRepository.existsByEventIdAndVolunteerProfileId(10L, 20L))
            .thenReturn(true);

        assertThatThrownBy(() -> eventService.register(
            10L,
            authentication("volunteer@example.com", UserRole.VOLUNTEER)
        ))
            .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void rejectsRegistrationWhenCapacityIsFull() {
        when(eventRepository.findById(10L)).thenReturn(Optional.of(event));
        when(userRepository.findByEmail("volunteer@example.com")).thenReturn(Optional.of(volunteer));
        when(volunteerRepository.findByUserId(2L))
            .thenReturn(Optional.of(volunteerProfile));
        when(registrationRepository.existsByEventIdAndVolunteerProfileId(10L, 20L))
            .thenReturn(false);
        when(registrationRepository.countByEventIdAndRegistrationStatusIn(
            10L,
            List.of(RegistrationStatus.PENDING, RegistrationStatus.APPROVED)
        )).thenReturn(1L);

        assertThatThrownBy(() -> eventService.register(
            10L,
            authentication("volunteer@example.com", UserRole.VOLUNTEER)
        ))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Event capacity is full");
        assertThat(event.getStatus()).isEqualTo(EventStatus.FULL);
    }

    private UsernamePasswordAuthenticationToken authentication(
        String email,
        UserRole role
    ) {
        return new UsernamePasswordAuthenticationToken(
            email,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_" + role.name()))
        );
    }
}
