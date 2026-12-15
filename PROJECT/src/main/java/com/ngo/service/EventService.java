package com.ngo.service;

import com.ngo.dto.request.AttendanceUpdateRequest;
import com.ngo.dto.request.EventRegistrationStatusUpdateRequest;
import com.ngo.dto.request.EventRequest;
import com.ngo.dto.request.EventStatusUpdateRequest;
import com.ngo.dto.request.EventUpdateRequest;
import com.ngo.dto.response.EventRegistrationResponse;
import com.ngo.dto.response.EventResponse;
import com.ngo.dto.response.PageResponse;
import com.ngo.model.EventStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

public interface EventService {

    EventResponse create(EventRequest request, Authentication authentication);

    EventResponse getById(Long id);

    PageResponse<EventResponse> getAll(EventStatus status, Pageable pageable);

    EventResponse update(
        Long id,
        EventUpdateRequest request,
        Authentication authentication
    );

    EventResponse updateStatus(
        Long id,
        EventStatusUpdateRequest request,
        Authentication authentication
    );

    void cancel(Long id, Authentication authentication);

    EventRegistrationResponse register(Long eventId, Authentication authentication);

    PageResponse<EventRegistrationResponse> getRegistrations(
        Long eventId,
        Pageable pageable,
        Authentication authentication
    );

    PageResponse<EventRegistrationResponse> getMyRegistrations(
        Pageable pageable,
        Authentication authentication
    );

    EventRegistrationResponse updateRegistrationStatus(
        Long eventId,
        Long registrationId,
        EventRegistrationStatusUpdateRequest request,
        Authentication authentication
    );

    EventRegistrationResponse updateAttendance(
        Long eventId,
        Long registrationId,
        AttendanceUpdateRequest request,
        Authentication authentication
    );

    void cancelRegistration(
        Long eventId,
        Long registrationId,
        Authentication authentication
    );
}
