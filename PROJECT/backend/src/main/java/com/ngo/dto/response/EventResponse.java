package com.ngo.dto.response;

import com.ngo.model.EventStatus;

import java.time.LocalDateTime;

public record EventResponse(
    Long id,
    String title,
    String description,
    String location,
    LocalDateTime eventDate,
    Integer capacity,
    EventStatus status,
    Long coordinatorId,
    String coordinatorName
) {
}
