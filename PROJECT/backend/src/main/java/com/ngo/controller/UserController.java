package com.ngo.controller;

import com.ngo.dto.request.UserProfileUpdateRequest;
import com.ngo.dto.request.UserRoleUpdateRequest;
import com.ngo.dto.response.PageResponse;
import com.ngo.dto.response.UserResponse;
import com.ngo.service.UserManagementService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserManagementService userManagementService;

    public UserController(UserManagementService userManagementService) {
        this.userManagementService = userManagementService;
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(userManagementService.getMyProfile(authentication));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateMyProfile(
        @Valid @RequestBody UserProfileUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            userManagementService.updateMyProfile(request, authentication)
        );
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<UserResponse>> getAll(
        @RequestParam(required = false, defaultValue = "") String search,
        @RequestParam(defaultValue = "0") int page,
        @RequestParam(defaultValue = "20") int size
    ) {
        return ResponseEntity.ok(userManagementService.getAll(search, page, size));
    }

    @PatchMapping("/{id}/role")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserResponse> updateRole(
        @PathVariable Long id,
        @Valid @RequestBody UserRoleUpdateRequest request
    ) {
        return ResponseEntity.ok(userManagementService.updateRole(id, request));
    }
}
