package com.ngo.service;

import com.ngo.dto.request.UserProfileUpdateRequest;
import com.ngo.dto.request.UserRoleUpdateRequest;
import com.ngo.dto.response.PageResponse;
import com.ngo.dto.response.UserResponse;
import org.springframework.security.core.Authentication;

public interface UserManagementService {

    UserResponse getMyProfile(Authentication authentication);

    UserResponse updateMyProfile(
        UserProfileUpdateRequest request,
        Authentication authentication
    );

    PageResponse<UserResponse> getAll(String search, int page, int size);

    UserResponse updateRole(Long id, UserRoleUpdateRequest request);
}
