package com.ngo.service;

import com.ngo.dto.request.CampaignRequest;
import com.ngo.dto.request.CampaignStatusUpdateRequest;
import com.ngo.dto.request.CampaignUpdateRequest;
import com.ngo.dto.response.CampaignResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.model.CampaignStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface CampaignService {

    CampaignResponse create(CampaignRequest request, Authentication authentication);

    CampaignResponse getById(Long id);

    PageResponse<CampaignResponse> getAll(
        CampaignStatus status,
        Pageable pageable
    );

    CampaignResponse update(
        Long id,
        CampaignUpdateRequest request,
        Authentication authentication
    );

    CampaignResponse updateStatus(
        Long id,
        CampaignStatusUpdateRequest request,
        Authentication authentication
    );

    void cancel(Long id, Authentication authentication);
}
