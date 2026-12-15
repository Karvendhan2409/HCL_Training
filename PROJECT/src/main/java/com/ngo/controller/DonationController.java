package com.ngo.controller;

import com.ngo.dto.request.DonationRequest;
import com.ngo.dto.request.DonationStatusUpdateRequest;
import com.ngo.dto.request.DonationUpdateRequest;
import com.ngo.dto.response.DonationResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.model.DonationStatus;
import com.ngo.service.DonationService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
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
@RequestMapping("/api/donations")
public class DonationController {

    private final DonationService donationService;

    public DonationController(DonationService donationService) {
        this.donationService = donationService;
    }

    @PostMapping
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<DonationResponse> create(
        @Valid @RequestBody DonationRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(donationService.create(request, authentication));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<PageResponse<DonationResponse>> getAll(
        @RequestParam(required = false) DonationStatus status,
        @PageableDefault(size = 10, sort = "donatedAt", direction = Sort.Direction.DESC)
        Pageable pageable
    ) {
        return ResponseEntity.ok(donationService.getAll(status, pageable));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('DONOR')")
    public ResponseEntity<PageResponse<DonationResponse>> getMyDonations(
        @PageableDefault(size = 10, sort = "donatedAt", direction = Sort.Direction.DESC)
        Pageable pageable,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            donationService.getMyDonations(pageable, authentication)
        );
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DONOR')")
    public ResponseEntity<DonationResponse> getById(
        @PathVariable Long id,
        Authentication authentication
    ) {
        return ResponseEntity.ok(donationService.getById(id, authentication));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DONOR')")
    public ResponseEntity<DonationResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody DonationUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            donationService.update(id, request, authentication)
        );
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DonationResponse> updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody DonationStatusUpdateRequest request
    ) {
        return ResponseEntity.ok(donationService.updateStatus(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DONOR')")
    public ResponseEntity<Void> cancel(
        @PathVariable Long id,
        Authentication authentication
    ) {
        donationService.cancel(id, authentication);
        return ResponseEntity.noContent().build();
    }
}
