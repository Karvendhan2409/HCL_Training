package com.ngo.service;

import com.ngo.dto.request.CampaignRequest;
import com.ngo.dto.request.CampaignStatusUpdateRequest;
import com.ngo.dto.response.CampaignResponse;
import com.ngo.exception.BusinessRuleException;
import com.ngo.model.Campaign;
import com.ngo.model.CampaignStatus;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.repository.CampaignRepository;
import com.ngo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CampaignServiceTest {

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private UserRepository userRepository;

    private CampaignServiceImpl campaignService;
    private User coordinator;

    @BeforeEach
    void setUp() {
        campaignService = new CampaignServiceImpl(
            campaignRepository,
            userRepository,
            new CampaignMapper()
        );
        coordinator = new User(
            "Test Coordinator",
            "coordinator@example.com",
            "hash",
            UserRole.NGO_COORDINATOR
        );
        ReflectionTestUtils.setField(coordinator, "id", 1L);
    }

    @Test
    void createsDraftCampaignForCoordinator() {
        when(userRepository.findByEmail("coordinator@example.com"))
            .thenReturn(Optional.of(coordinator));
        when(campaignRepository.save(any(Campaign.class))).thenAnswer(invocation ->
            invocation.getArgument(0)
        );

        CampaignResponse response = campaignService.create(
            new CampaignRequest(
                "  Community Food Drive ",
                "Description",
                BigDecimal.valueOf(5000),
                LocalDate.now(),
                LocalDate.now().plusDays(30)
            ),
            authentication("coordinator@example.com", UserRole.NGO_COORDINATOR)
        );

        assertThat(response.title()).isEqualTo("Community Food Drive");
        assertThat(response.status()).isEqualTo(CampaignStatus.DRAFT);
        assertThat(response.createdByName()).isEqualTo("Test Coordinator");
    }

    @Test
    void rejectsInvalidCampaignDates() {
        when(userRepository.findByEmail("coordinator@example.com"))
            .thenReturn(Optional.of(coordinator));

        assertThatThrownBy(() -> campaignService.create(
            new CampaignRequest(
                "Invalid Campaign",
                null,
                BigDecimal.valueOf(5000),
                LocalDate.now().plusDays(10),
                LocalDate.now().plusDays(5)
            ),
            authentication("coordinator@example.com", UserRole.NGO_COORDINATOR)
        ))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("End date cannot be before start date");
    }

    @Test
    void rejectsInvalidStatusTransition() {
        Campaign campaign = campaign(
            CampaignStatus.CANCELLED,
            coordinator
        );
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(campaign));
        when(userRepository.findByEmail("coordinator@example.com"))
            .thenReturn(Optional.of(coordinator));

        assertThatThrownBy(() -> campaignService.updateStatus(
            1L,
            new CampaignStatusUpdateRequest(CampaignStatus.ACTIVE),
            authentication("coordinator@example.com", UserRole.NGO_COORDINATOR)
        ))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Invalid campaign status transition");
    }

    @Test
    void rejectsCoordinatorManagingAnotherUsersCampaign() {
        User otherCoordinator = new User(
            "Other Coordinator",
            "other@example.com",
            "hash",
            UserRole.NGO_COORDINATOR
        );
        ReflectionTestUtils.setField(otherCoordinator, "id", 2L);
        Campaign campaign = campaign(CampaignStatus.DRAFT, otherCoordinator);
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(campaign));
        when(userRepository.findByEmail("coordinator@example.com"))
            .thenReturn(Optional.of(coordinator));

        assertThatThrownBy(() -> campaignService.cancel(
            1L,
            authentication("coordinator@example.com", UserRole.NGO_COORDINATOR)
        ))
            .isInstanceOf(AccessDeniedException.class);
    }

    private Campaign campaign(CampaignStatus status, User creator) {
        return new Campaign(
            "Campaign",
            "Description",
            BigDecimal.valueOf(1000),
            LocalDate.now(),
            LocalDate.now().plusDays(30),
            status,
            creator
        );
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
