package com.ngo.service;

import com.ngo.dto.request.DonationRequest;
import com.ngo.dto.request.DonationStatusUpdateRequest;
import com.ngo.dto.request.DonationUpdateRequest;
import com.ngo.dto.response.DonationResponse;
import com.ngo.exception.BusinessRuleException;
import com.ngo.exception.ResourceNotFoundException;
import com.ngo.model.Campaign;
import com.ngo.model.CampaignStatus;
import com.ngo.model.Donation;
import com.ngo.model.DonationStatus;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.repository.CampaignRepository;
import com.ngo.repository.DonationRepository;
import com.ngo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DonationServiceTest {

    @Mock
    private DonationRepository donationRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private CampaignRepository campaignRepository;

    @Mock
    private NotificationService notificationService;

    private DonationServiceImpl donationService;
    private User donor;
    private Campaign campaign;

    @BeforeEach
    void setUp() {
        donationService = new DonationServiceImpl(
            donationRepository,
            userRepository,
            campaignRepository,
            new DonationMapper(),
            notificationService
        );
        donor = new User(
            "Test Donor",
            "donor@example.com",
            "hash",
            UserRole.DONOR
        );
        campaign = new Campaign(
            "Active Campaign",
            "Description",
            BigDecimal.valueOf(1000),
            LocalDate.now(),
            LocalDate.now().plusDays(30),
            CampaignStatus.ACTIVE,
            donor
        );
    }

    @Test
    void createsPendingDonationForAuthenticatedDonor() {
        UsernamePasswordAuthenticationToken authentication = donorAuthentication();
        when(userRepository.findByEmail("donor@example.com")).thenReturn(Optional.of(donor));
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(campaign));
        when(donationRepository.save(any(Donation.class))).thenAnswer(invocation ->
            invocation.getArgument(0)
        );

        DonationResponse response = donationService.create(
            new DonationRequest(BigDecimal.valueOf(250), 1L),
            authentication
        );

        assertThat(response.amount()).isEqualByComparingTo("250");
        assertThat(response.status()).isEqualTo(DonationStatus.PENDING);
        assertThat(response.donorName()).isEqualTo("Test Donor");
        assertThat(response.campaignTitle()).isEqualTo("Active Campaign");
    }

    @Test
    void rejectsDonationForInactiveCampaign() {
        Campaign inactiveCampaign = new Campaign(
            "Inactive Campaign",
            "Description",
            BigDecimal.valueOf(1000),
            LocalDate.now(),
            LocalDate.now().plusDays(30),
            CampaignStatus.PAUSED,
            donor
        );
        when(userRepository.findByEmail("donor@example.com")).thenReturn(Optional.of(donor));
        when(campaignRepository.findById(2L)).thenReturn(Optional.of(inactiveCampaign));

        assertThatThrownBy(() -> donationService.create(
            new DonationRequest(BigDecimal.valueOf(250), 2L),
            donorAuthentication()
        ))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessage("Campaign is not active");
    }

    @Test
    void rejectsAccessToAnotherDonorsDonation() {
        Donation donation = new Donation(
            donor,
            campaign,
            BigDecimal.valueOf(250),
            DonationStatus.PENDING,
            java.time.LocalDateTime.now()
        );
        when(donationRepository.findById(1L)).thenReturn(Optional.of(donation));

        assertThatThrownBy(() -> donationService.getById(
            1L,
            authentication("other@example.com", UserRole.DONOR)
        ))
            .isInstanceOf(AccessDeniedException.class);
    }

    @Test
    void rejectsInvalidStatusTransition() {
        Donation donation = new Donation(
            donor,
            campaign,
            BigDecimal.valueOf(250),
            DonationStatus.CANCELLED,
            java.time.LocalDateTime.now()
        );
        when(donationRepository.findById(1L)).thenReturn(Optional.of(donation));

        assertThatThrownBy(() -> donationService.updateStatus(
            1L,
            new DonationStatusUpdateRequest(DonationStatus.CONFIRMED)
        ))
            .isInstanceOf(BusinessRuleException.class)
            .hasMessageContaining("Invalid donation status transition");
    }

    @Test
    void updatesPendingDonationForOwner() {
        Donation donation = new Donation(
            donor,
            null,
            BigDecimal.valueOf(100),
            DonationStatus.PENDING,
            java.time.LocalDateTime.now()
        );
        when(donationRepository.findById(1L)).thenReturn(Optional.of(donation));
        when(campaignRepository.findById(1L)).thenReturn(Optional.of(campaign));

        DonationResponse response = donationService.update(
            1L,
            new DonationUpdateRequest(BigDecimal.valueOf(325), 1L),
            donorAuthentication()
        );

        assertThat(response.amount()).isEqualByComparingTo("325");
        assertThat(response.campaignTitle()).isEqualTo("Active Campaign");
    }

    @Test
    void cancelsPendingDonationForOwner() {
        Donation donation = new Donation(
            donor,
            campaign,
            BigDecimal.valueOf(100),
            DonationStatus.PENDING,
            java.time.LocalDateTime.now()
        );
        when(donationRepository.findById(1L)).thenReturn(Optional.of(donation));

        donationService.cancel(1L, donorAuthentication());

        assertThat(donation.getStatus()).isEqualTo(DonationStatus.CANCELLED);
    }

    @Test
    void rejectsMissingDonation() {
        when(donationRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> donationService.getById(
            99L,
            donorAuthentication()
        ))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Donation not found");
    }

    private UsernamePasswordAuthenticationToken donorAuthentication() {
        return authentication("donor@example.com", UserRole.DONOR);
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
