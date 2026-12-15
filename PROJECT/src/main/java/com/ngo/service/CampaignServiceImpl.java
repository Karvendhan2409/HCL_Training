package com.ngo.service;

import com.ngo.dto.request.CampaignRequest;
import com.ngo.dto.request.CampaignStatusUpdateRequest;
import com.ngo.dto.request.CampaignUpdateRequest;
import com.ngo.dto.response.CampaignResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.exception.BusinessRuleException;
import com.ngo.exception.ResourceNotFoundException;
import com.ngo.model.Campaign;
import com.ngo.model.CampaignStatus;
import com.ngo.model.User;
import com.ngo.model.UserRole;
import com.ngo.repository.CampaignRepository;
import com.ngo.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class CampaignServiceImpl implements CampaignService {

    private final CampaignRepository campaignRepository;
    private final UserRepository userRepository;
    private final CampaignMapper campaignMapper;

    public CampaignServiceImpl(
        CampaignRepository campaignRepository,
        UserRepository userRepository,
        CampaignMapper campaignMapper
    ) {
        this.campaignRepository = campaignRepository;
        this.userRepository = userRepository;
        this.campaignMapper = campaignMapper;
    }

    @Override
    @Transactional
    public CampaignResponse create(
        CampaignRequest request,
        Authentication authentication
    ) {
        User creator = findCurrentUser(authentication);
        assertManagerRole(creator);
        validateDates(request.startDate(), request.endDate());

        Campaign campaign = new Campaign(
            request.title().trim(),
            normalizeNullable(request.description()),
            request.targetAmount(),
            request.startDate(),
            request.endDate(),
            CampaignStatus.DRAFT,
            creator
        );
        return campaignMapper.toResponse(campaignRepository.save(campaign));
    }

    @Override
    @Transactional(readOnly = true)
    public CampaignResponse getById(Long id) {
        return campaignMapper.toResponse(findCampaign(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<CampaignResponse> getAll(
        CampaignStatus status,
        Pageable pageable
    ) {
        Page<CampaignResponse> campaigns = status == null
            ? campaignRepository.findAll(pageable).map(campaignMapper::toResponse)
            : campaignRepository.findAllByStatus(status, pageable)
                .map(campaignMapper::toResponse);
        return PageResponse.from(campaigns);
    }

    @Override
    @Transactional
    public CampaignResponse update(
        Long id,
        CampaignUpdateRequest request,
        Authentication authentication
    ) {
        Campaign campaign = findCampaign(id);
        User currentUser = findCurrentUser(authentication);
        assertCanManage(campaign, currentUser);
        assertEditable(campaign);
        validateDates(request.startDate(), request.endDate());

        campaign.setTitle(request.title().trim());
        campaign.setDescription(normalizeNullable(request.description()));
        campaign.setTargetAmount(request.targetAmount());
        campaign.setStartDate(request.startDate());
        campaign.setEndDate(request.endDate());
        return campaignMapper.toResponse(campaign);
    }

    @Override
    @Transactional
    public CampaignResponse updateStatus(
        Long id,
        CampaignStatusUpdateRequest request,
        Authentication authentication
    ) {
        Campaign campaign = findCampaign(id);
        User currentUser = findCurrentUser(authentication);
        assertCanManage(campaign, currentUser);
        validateStatusTransition(campaign.getStatus(), request.status());
        campaign.setStatus(request.status());
        return campaignMapper.toResponse(campaign);
    }

    @Override
    @Transactional
    public void cancel(Long id, Authentication authentication) {
        Campaign campaign = findCampaign(id);
        User currentUser = findCurrentUser(authentication);
        assertCanManage(campaign, currentUser);
        if (campaign.getStatus() == CampaignStatus.COMPLETED
            || campaign.getStatus() == CampaignStatus.CANCELLED) {
            throw new BusinessRuleException("This campaign is already closed");
        }
        campaign.setStatus(CampaignStatus.CANCELLED);
    }

    private Campaign findCampaign(Long id) {
        return campaignRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
    }

    private User findCurrentUser(Authentication authentication) {
        return userRepository.findByEmail(authentication.getName())
            .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    private void assertManagerRole(User user) {
        if (user.getRole() != UserRole.ADMIN
            && user.getRole() != UserRole.NGO_COORDINATOR) {
            throw new AccessDeniedException("Only administrators and coordinators can manage campaigns");
        }
    }

    private void assertCanManage(Campaign campaign, User currentUser) {
        assertManagerRole(currentUser);
        if (currentUser.getRole() != UserRole.ADMIN
            && !campaign.getCreatedBy().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You cannot manage this campaign");
        }
    }

    private void assertEditable(Campaign campaign) {
        if (campaign.getStatus() == CampaignStatus.COMPLETED
            || campaign.getStatus() == CampaignStatus.CANCELLED) {
            throw new BusinessRuleException("Completed or cancelled campaigns cannot be updated");
        }
    }

    private void validateDates(LocalDate startDate, LocalDate endDate) {
        if (endDate.isBefore(startDate)) {
            throw new BusinessRuleException("End date cannot be before start date");
        }
    }

    private void validateStatusTransition(
        CampaignStatus currentStatus,
        CampaignStatus nextStatus
    ) {
        boolean allowed = switch (currentStatus) {
            case DRAFT -> nextStatus == CampaignStatus.ACTIVE
                || nextStatus == CampaignStatus.CANCELLED;
            case ACTIVE -> nextStatus == CampaignStatus.PAUSED
                || nextStatus == CampaignStatus.COMPLETED
                || nextStatus == CampaignStatus.CANCELLED;
            case PAUSED -> nextStatus == CampaignStatus.ACTIVE
                || nextStatus == CampaignStatus.CANCELLED;
            case COMPLETED, CANCELLED -> false;
        };
        if (!allowed) {
            throw new BusinessRuleException(
                "Invalid campaign status transition from " + currentStatus + " to " + nextStatus
            );
        }
    }

    private String normalizeNullable(String value) {
        if (value == null) {
            return null;
        }
        String normalized = value.trim();
        return normalized.isEmpty() ? null : normalized;
    }
}
