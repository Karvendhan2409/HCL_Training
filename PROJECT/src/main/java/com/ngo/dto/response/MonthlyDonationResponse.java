package com.ngo.dto.response;

import java.math.BigDecimal;

public record MonthlyDonationResponse(
    int year,
    int month,
    BigDecimal totalAmount,
    long donationCount
) {
}
