package com.ngo.dto.response;

import com.ngo.model.DonationStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DonationResponse(
    Long id,
    BigDecimal amount,
    LocalDateTime donatedAt,
    DonationStatus status,
    Long donorId,
    String donorName,
    Long campaignId,
    String campaignTitle
) {
}
