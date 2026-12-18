package com.ngo.dto.response;

import com.ngo.model.AttendanceStatus;
import com.ngo.model.RegistrationStatus;

import java.time.LocalDateTime;

public record EventRegistrationResponse(
    Long id,
    Long eventId,
    String eventTitle,
    Long volunteerProfileId,
    String volunteerName,
    RegistrationStatus status,
    AttendanceStatus attendance,
    LocalDateTime registeredAt,
    LocalDateTime reviewedAt,
    String reviewedByName
) {
}
