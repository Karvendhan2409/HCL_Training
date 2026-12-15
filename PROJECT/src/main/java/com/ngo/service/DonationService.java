package com.ngo.service;

import com.ngo.dto.request.DonationRequest;
import com.ngo.dto.request.DonationStatusUpdateRequest;
import com.ngo.dto.request.DonationUpdateRequest;
import com.ngo.dto.response.DonationResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.model.DonationStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface DonationService {

    DonationResponse create(DonationRequest request, Authentication authentication);

    DonationResponse getById(Long id, Authentication authentication);

    PageResponse<DonationResponse> getMyDonations(
        Pageable pageable,
        Authentication authentication
    );

    PageResponse<DonationResponse> getAll(
        DonationStatus status,
        Pageable pageable
    );

    DonationResponse update(
        Long id,
        DonationUpdateRequest request,
        Authentication authentication
    );

    DonationResponse updateStatus(
        Long id,
        DonationStatusUpdateRequest request
    );

    void cancel(Long id, Authentication authentication);
}
