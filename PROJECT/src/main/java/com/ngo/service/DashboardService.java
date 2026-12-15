package com.ngo.service;

import com.ngo.dto.response.DashboardResponse;
import com.ngo.dto.response.MonthlyDonationResponse;

import java.util.List;

public interface DashboardService {

    DashboardResponse getDashboard();

    List<MonthlyDonationResponse> getMonthlyDonationReport(Integer year);
}
