package com.ngo.dto.request;

import com.ngo.model.RegistrationStatus;
import jakarta.validation.constraints.NotNull;

public record EventRegistrationStatusUpdateRequest(
    @NotNull(message = "Registration status is required")
    RegistrationStatus status
) {
}
