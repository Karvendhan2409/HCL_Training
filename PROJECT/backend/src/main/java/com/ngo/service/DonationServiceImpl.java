package com.ngo.service;

import com.ngo.dto.request.DonationRequest;
import com.ngo.dto.request.DonationStatusUpdateRequest;
import com.ngo.dto.request.DonationUpdateRequest;
import com.ngo.dto.response.DonationResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.exception.BusinessRuleException;
import com.ngo.exception.ResourceNotFoundException;
import com.ngo.model.Campaign;
import com.ngo.model.CampaignStatus;
import com.ngo.model.Donation;
import com.ngo.model.DonationStatus;
import com.ngo.model.NotificationType;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.repository.CampaignRepository;
import com.ngo.repository.DonationRepository;
import com.ngo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DonationServiceImpl implements DonationService {

    private final DonationRepository donationRepository;
    private final UserRepository userRepository;
    private final CampaignRepository campaignRepository;
    private final DonationMapper donationMapper;
    private final NotificationService notificationService;

    public DonationServiceImpl(
        DonationRepository donationRepository,
        UserRepository userRepository,
        CampaignRepository campaignRepository,
        DonationMapper donationMapper,
        NotificationService notificationService
    ) {
        this.donationRepository = donationRepository;
        this.userRepository = userRepository;
        this.campaignRepository = campaignRepository;
        this.donationMapper = donationMapper;
        this.notificationService = notificationService;
    }

    @Override
    @Transactional
    public DonationResponse create(
        DonationRequest request,
        Authentication authentication
    ) {
        User donor = findCurrentUser(authentication);
        Campaign campaign = findActiveCampaign(request.campaignId());

        Donation donation = new Donation(
            donor,
            campaign,
            request.amount(),
            DonationStatus.PENDING,
            LocalDateTime.now()
        );
        Donation saved = donationRepository.save(donation);
        notificationService.create(
            donor,
            "Donation recorded",
            "Your donation of " + request.amount() + " is awaiting confirmation.",
            NotificationType.DONATION
        );
        return donationMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public DonationResponse getById(Long id, Authentication authentication) {
        Donation donation = findDonation(id);
        assertCanManage(donation, authentication);
        return donationMapper.toResponse(donation);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonationResponse> getMyDonations(
        Pageable pageable,
        Authentication authentication
    ) {
        User donor = findCurrentUser(authentication);
        Page<DonationResponse> donations = donationRepository
            .findByDonorId(donor.getId(), pageable)
            .map(donationMapper::toResponse);
        return PageResponse.from(donations);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<DonationResponse> getAll(
        DonationStatus status,
        Pageable pageable
    ) {
        Page<DonationResponse> donations = status == null
            ? donationRepository.findAll(pageable).map(donationMapper::toResponse)
            : donationRepository.findAllByStatus(status, pageable)
                .map(donationMapper::toResponse);
        return PageResponse.from(donations);
    }

    @Override
    @Transactional
    public DonationResponse update(
        Long id,
        DonationUpdateRequest request,
        Authentication authentication
    ) {
        Donation donation = findDonation(id);
        assertCanManage(donation, authentication);
        if (donation.getStatus() != DonationStatus.PENDING) {
            throw new BusinessRuleException("Only pending donations can be updated");
        }

        donation.setAmount(request.amount());
        donation.setCampaign(findActiveCampaign(request.campaignId()));
        return donationMapper.toResponse(donation);
    }

    @Override
    @Transactional
    public DonationResponse updateStatus(
        Long id,
        DonationStatusUpdateRequest request
    ) {
        Donation donation = findDonation(id);
        validateStatusTransition(donation.getStatus(), request.status());
        donation.setStatus(request.status());
        return donationMapper.toResponse(donation);
    }

    @Override
    @Transactional
    public void cancel(Long id, Authentication authentication) {
        Donation donation = findDonation(id);
        assertCanManage(donation, authentication);

        boolean admin = hasRole(authentication, UserRole.ADMIN);
        if (!admin && donation.getStatus() != DonationStatus.PENDING) {
            throw new BusinessRuleException("Donors can only cancel pending donations");
        }
        if (donation.getStatus() == DonationStatus.REFUNDED
            || donation.getStatus() == DonationStatus.CANCELLED) {
            throw new BusinessRuleException("This donation is already closed");
        }

        donation.setStatus(DonationStatus.CANCELLED);
    }

    private Donation findDonation(Long id) {
        return donationRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Donation not found"));
    }

    private Campaign findActiveCampaign(Long campaignId) {
        if (campaignId == null) {
            return null;
        }
        Campaign campaign = campaignRepository.findById(campaignId)
            .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
        if (campaign.getStatus() != CampaignStatus.ACTIVE) {
            throw new BusinessRuleException("Campaign is not active");
        }
        return campaign;
    }

    private User findCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private void assertCanManage(Donation donation, Authentication authentication) {
        if (hasRole(authentication, UserRole.ADMIN)) {
            return;
        }
        if (!donation.getDonor().getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException("You cannot access this donation");
        }
    }

    private boolean hasRole(Authentication authentication, UserRole role) {
        return authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_" + role.name()));
    }

    private void validateStatusTransition(
        DonationStatus currentStatus,
        DonationStatus nextStatus
    ) {
        boolean allowed = switch (currentStatus) {
            case PENDING -> nextStatus == DonationStatus.CONFIRMED
                || nextStatus == DonationStatus.CANCELLED;
            case CONFIRMED -> nextStatus == DonationStatus.REFUND_REQUESTED;
            case REFUND_REQUESTED -> nextStatus == DonationStatus.REFUNDED
                || nextStatus == DonationStatus.CANCELLED;
            case REFUNDED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new BusinessRuleException(
                "Invalid donation status transition from " + currentStatus + " to " + nextStatus
            );
        }
    }
}
