package com.ngo.controller;

import com.ngo.dto.request.VolunteerApprovalRequest;
import com.ngo.dto.request.VolunteerRequest;
import com.ngo.dto.response.PageResponse;
import com.ngo.dto.response.VolunteerResponse;
import com.ngo.model.VolunteerApplicationStatus;
import com.ngo.service.VolunteerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/volunteers")
public class VolunteerController {

    private final VolunteerService volunteerService;

    public VolunteerController(VolunteerService volunteerService) {
        this.volunteerService = volunteerService;
    }

    @PostMapping("/me")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<VolunteerResponse> create(
        @Valid @RequestBody VolunteerRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(volunteerService.create(request, authentication));
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<VolunteerResponse> update(
        @Valid @RequestBody VolunteerRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(volunteerService.update(request, authentication));
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<VolunteerResponse> getMyProfile(
        Authentication authentication
    ) {
        return ResponseEntity.ok(volunteerService.getMyProfile(authentication));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<PageResponse<VolunteerResponse>> getAll(
        @RequestParam(required = false) VolunteerApplicationStatus status,
        @PageableDefault(size = 10, sort = "createdAt", direction = Sort.Direction.DESC)
        Pageable pageable
    ) {
        return ResponseEntity.ok(volunteerService.getAll(status, pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<VolunteerResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(volunteerService.getById(id));
    }

    @PatchMapping("/{id}/approval")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<VolunteerResponse> updateApproval(
        @PathVariable Long id,
        @Valid @RequestBody VolunteerApprovalRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            volunteerService.updateApproval(id, request, authentication)
        );
    }
}
