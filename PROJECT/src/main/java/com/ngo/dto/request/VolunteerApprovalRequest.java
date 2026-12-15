package com.ngo.dto.request;

import com.ngo.model.VolunteerApplicationStatus;
import jakarta.validation.constraints.NotNull;

public record VolunteerApprovalRequest(
    @NotNull(message = "Approval status is required")
    VolunteerApplicationStatus status
) {
}
