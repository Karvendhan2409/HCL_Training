package com.ngo.service;

import com.ngo.dto.request.VolunteerApprovalRequest;
import com.ngo.dto.request.VolunteerRequest;
import com.ngo.dto.response.VolunteerResponse;
import com.ngo.exception.BusinessRuleException;
import com.ngo.exception.DuplicateResourceException;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.model.VolunteerApplicationStatus;
import com.ngo.model.VolunteerProfile;
import com.ngo.repository.SkillRepository;
import com.ngo.repository.UserRepository;
import com.ngo.repository.VolunteerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VolunteerServiceTest {

    @Mock
    private VolunteerRepository volunteerRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private SkillRepository skillRepository;

    @Mock
    private NotificationService notificationService;

    private VolunteerServiceImpl volunteerService;
    private User volunteer;
    private User administrator;

    @BeforeEach
    void setUp() {
        volunteerService = new VolunteerServiceImpl(
            volunteerRepository,
            userRepository,
            skillRepository,
            new VolunteerMapper(),
            notificationService
        );
        volunteer = new User(
            "Test Volunteer",
            "volunteer@example.com",
            "hash",
            UserRole.VOLUNTEER
        );
        org.springframework.test.util.ReflectionTestUtils.setField(volunteer, "id", 2L);
        administrator = new User(
            "Test Admin",
            "admin@example.com",
            "hash",
            UserRole.ADMIN
        );
    }

    @Test
    void createsPendingProfileAndNormalizesSkills() {
        when(volunteerRepository.existsByUserId(2L)).thenReturn(false);
        when(userRepository.findByEmail("volunteer@example.com")).thenReturn(Optional.of(volunteer));
        when(skillRepository.findByNameIgnoreCase("First Aid")).thenReturn(Optional.empty());
        when(skillRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(volunteerRepository.save(any(VolunteerProfile.class))).thenAnswer(invocation ->
            invocation.getArgument(0)
        );

        VolunteerResponse response = volunteerService.create(
            new VolunteerRequest(
                "Community support",
                "Education",
                "Weekends",
                Set.of("First Aid")
            ),
            authentication("volunteer@example.com", UserRole.VOLUNTEER)
        );

        assertThat(response.approvalStatus()).isEqualTo(VolunteerApplicationStatus.PENDING);
        assertThat(response.skills()).containsExactly("First Aid");
        assertThat(response.email()).isEqualTo("volunteer@example.com");
    }

    @Test
    void rejectsDuplicateProfile() {
        when(userRepository.findByEmail("volunteer@example.com")).thenReturn(Optional.of(volunteer));
        when(volunteerRepository.existsByUserId(2L)).thenReturn(true);

        assertThatThrownBy(() -> volunteerService.create(
            new VolunteerRequest(null, null, null, Set.of()),
            authentication("volunteer@example.com", UserRole.VOLUNTEER)
        ))
            .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void approvesPendingApplication() {
        VolunteerProfile profile = new VolunteerProfile(
            volunteer,
            null,
            null,
            null,
            VolunteerApplicationStatus.PENDING
        );
        when(volunteerRepository.findById(1L)).thenReturn(Optional.of(profile));
        when(userRepository.findByEmail("admin@example.com")).thenReturn(Optional.of(administrator));

        VolunteerResponse response = volunteerService.updateApproval(
            1L,
            new VolunteerApprovalRequest(VolunteerApplicationStatus.APPROVED),
            authentication("admin@example.com", UserRole.ADMIN)
        );

        assertThat(response.approvalStatus()).isEqualTo(VolunteerApplicationStatus.APPROVED);
        assertThat(response.approvedByName()).isEqualTo("Test Admin");
        assertThat(response.approvedAt()).isNotNull();
    }

    @Test
    void rejectsApprovalForAlreadyReviewedApplication() {
        VolunteerProfile profile = new VolunteerProfile(
            volunteer,
            null,
            null,
            null,
            VolunteerApplicationStatus.APPROVED
        );
        when(volunteerRepository.findById(1L)).thenReturn(Optional.of(profile));

        assertThatThrownBy(() -> volunteerService.updateApproval(
            1L,
            new VolunteerApprovalRequest(VolunteerApplicationStatus.REJECTED),
            authentication("admin@example.com", UserRole.ADMIN)
        ))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Only pending applications can be reviewed");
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
