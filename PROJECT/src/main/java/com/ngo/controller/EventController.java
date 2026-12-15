package com.ngo.controller;

import com.ngo.dto.request.AttendanceUpdateRequest;
import com.ngo.dto.request.EventRegistrationStatusUpdateRequest;
import com.ngo.dto.request.EventRequest;
import com.ngo.dto.request.EventStatusUpdateRequest;
import com.ngo.dto.request.EventUpdateRequest;
import com.ngo.dto.response.EventRegistrationResponse;
import com.ngo.dto.response.EventResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.model.EventStatus;
import com.ngo.service.EventService;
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
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;

    public EventController(EventService eventService) {
        this.eventService = eventService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<EventResponse> create(
        @Valid @RequestBody EventRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(eventService.create(request, authentication));
    }

    @GetMapping
    public ResponseEntity<PageResponse<EventResponse>> getAll(
        @RequestParam(required = false) EventStatus status,
        @PageableDefault(size = 10, sort = "eventDate", direction = Sort.Direction.ASC)
        Pageable pageable
    ) {
        return ResponseEntity.ok(eventService.getAll(status, pageable));
    }

    @GetMapping("/registrations/my")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<PageResponse<EventRegistrationResponse>> getMyRegistrations(
        @PageableDefault(size = 10, sort = "registeredAt", direction = Sort.Direction.DESC)
        Pageable pageable,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            eventService.getMyRegistrations(pageable, authentication)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<EventResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(eventService.getById(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<EventResponse> update(
        @PathVariable Long id,
        @Valid @RequestBody EventUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(eventService.update(id, request, authentication));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<EventResponse> updateStatus(
        @PathVariable Long id,
        @Valid @RequestBody EventStatusUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            eventService.updateStatus(id, request, authentication)
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<Void> cancel(
        @PathVariable Long id,
        Authentication authentication
    ) {
        eventService.cancel(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/register")
    @PreAuthorize("hasRole('VOLUNTEER')")
    public ResponseEntity<EventRegistrationResponse> register(
        @PathVariable Long id,
        Authentication authentication
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(eventService.register(id, authentication));
    }

    @GetMapping("/{id}/registrations")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<PageResponse<EventRegistrationResponse>> getRegistrations(
        @PathVariable Long id,
        @PageableDefault(size = 10, sort = "registeredAt", direction = Sort.Direction.DESC)
        Pageable pageable,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            eventService.getRegistrations(id, pageable, authentication)
        );
    }

    @PatchMapping("/{eventId}/registrations/{registrationId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<EventRegistrationResponse> updateRegistrationStatus(
        @PathVariable Long eventId,
        @PathVariable Long registrationId,
        @Valid @RequestBody EventRegistrationStatusUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            eventService.updateRegistrationStatus(
                eventId,
                registrationId,
                request,
                authentication
            )
        );
    }

    @PatchMapping("/{eventId}/registrations/{registrationId}/attendance")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<EventRegistrationResponse> updateAttendance(
        @PathVariable Long eventId,
        @PathVariable Long registrationId,
        @Valid @RequestBody AttendanceUpdateRequest request,
        Authentication authentication
    ) {
        return ResponseEntity.ok(
            eventService.updateAttendance(
                eventId,
                registrationId,
                request,
                authentication
            )
        );
    }

    @DeleteMapping("/{eventId}/registrations/{registrationId}")
    public ResponseEntity<Void> cancelRegistration(
        @PathVariable Long eventId,
        @PathVariable Long registrationId,
        Authentication authentication
    ) {
        eventService.cancelRegistration(eventId, registrationId, authentication);
        return ResponseEntity.noContent().build();
    }
}
