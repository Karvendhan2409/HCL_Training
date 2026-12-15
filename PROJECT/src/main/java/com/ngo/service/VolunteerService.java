package com.ngo.service;

import com.ngo.dto.request.VolunteerApprovalRequest;
import com.ngo.dto.request.VolunteerRequest;
import com.ngo.dto.response.PageResponse;
import com.ngo.dto.response.VolunteerResponse;
import com.ngo.model.VolunteerApplicationStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface VolunteerService {

    VolunteerResponse create(VolunteerRequest request, Authentication authentication);

    VolunteerResponse update(VolunteerRequest request, Authentication authentication);

    VolunteerResponse getMyProfile(Authentication authentication);

    VolunteerResponse getById(Long id);

    PageResponse<VolunteerResponse> getAll(
        VolunteerApplicationStatus status,
        Pageable pageable
    );

    VolunteerResponse updateApproval(
        Long id,
        VolunteerApprovalRequest request,
        Authentication authentication
    );
}
