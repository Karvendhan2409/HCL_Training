package com.ngo.controller;

import com.ngo.dto.request.CampaignRequest;
import com.ngo.dto.request.CampaignStatusUpdateRequest;
import com.ngo.dto.request.CampaignUpdateRequest;
import com.ngo.dto.response.CampaignResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.model.CampaignStatus;
import com.ngo.service.CampaignService;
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
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<CampaignResponse> create(
        @Valid @RequestBody CampaignRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(campaignService.create(request, authentication));
    }

    @GetMapping
    public ResponseEntity<PageResponse<CampaignResponse>> getAll(
        @RequestParam(required = false) CampaignStatus status,
        @PageableDefault(size = 10, sort = "startDate", direction = Sort.Direction.ASC)
        Pageable pageable
    ) {
        return ResponseEntity.ok(campaignService.getAll(status, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<CampaignResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(campaignService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<CampaignResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody CampaignUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            campaignService.update(id, request, authentication)
        );
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<CampaignResponse> updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody CampaignStatusUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            campaignService.updateStatus(id, request, authentication)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<Void> cancel(
        @PathVariable Long id,
        Authentication authentication
    ) {
        campaignService.cancel(id, authentication);
        return ResponseEntity.noContent().build();
    }
}
