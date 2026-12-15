package com.ngo.dto.request;

import com.ngo.model.EventStatus;
import jakarta.validation.constraints.NotNull;

public record EventStatusUpdateRequest(
    @NotNull(message = "Status is required")
    EventStatus status
) {
}
