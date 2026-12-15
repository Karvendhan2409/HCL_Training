package com.ngo.dto.request;

import com.ngo.model.DonationStatus;
import jakarta.validation.constraints.NotNull;

public record DonationStatusUpdateRequest(
    @NotNull(message = "Status is required")
    DonationStatus status
) {
}
