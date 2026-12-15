package com.ngo.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
    BigDecimal confirmedDonationTotal,
    long confirmedDonationCount,
    BigDecimal averageDonationAmount,
    long approvedVolunteerCount,
    long upcomingEventCount,
    long completedEventCount,
    List<MonthlyDonationResponse> monthlyDonations
) {
}
