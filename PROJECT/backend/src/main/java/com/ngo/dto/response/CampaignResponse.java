package com.ngo.dto.response;

import com.ngo.model.CampaignStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CampaignResponse(
    Long id,
    String title,
    String description,
    BigDecimal targetAmount,
    LocalDate startDate,
    LocalDate endDate,
    CampaignStatus status,
    Long createdById,
    String createdByName
) {
}
