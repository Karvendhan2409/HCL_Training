package com.ngo.service;

import com.ngo.dto.request.UserProfileUpdateRequest;
import com.ngo.dto.request.UserRoleUpdateRequest;
import com.ngo.dto.response.PageResponse;
import com.ngo.dto.response.UserResponse;
import com.ngo.exception.ResourceNotFoundException;
import com.ngo.model.User;
import com.ngo.repository.UserRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserManagementServiceImpl implements UserManagementService {

    private final UserRepository userRepository;

    public UserManagementServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getMyProfile(Authentication authentication) {
        return toResponse(findByEmail(authentication.getName()));
    }

    @Override
    @Transactional
    public UserResponse updateMyProfile(
        UserProfileUpdateRequest request,
        Authentication authentication
    ) {
        User user = findByEmail(authentication.getName());
        user.setName(request.name().trim());
        return toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> getAll(String search, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return PageResponse.from(
            userRepository.search(search == null ? "" : search.trim(), pageable)
                .map(this::toResponse)
        );
    }

    @Override
    @Transactional
    public UserResponse updateRole(Long id, UserRoleUpdateRequest request) {
        User user = userRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setRole(request.role());
        return toResponse(user);
    }

    private User findByEmail(String email) {
        return userRepository.findByEmail(email)
            .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getRole());
    }
}
