package com.ngo.dto.request;

import com.ngo.model.CampaignStatus;
import jakarta.validation.constraints.NotNull;

public record CampaignStatusUpdateRequest(
    @NotNull(message = "Status is required")
    CampaignStatus status
) {
}
