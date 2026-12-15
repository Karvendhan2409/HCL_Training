package com.ngo.controller;

import com.ngo.dto.response.DashboardResponse;
import com.ngo.dto.response.MonthlyDonationResponse;
import com.ngo.service.DashboardService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/dashboard")
@Validated
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<DashboardResponse> getDashboard() {
        return ResponseEntity.ok(dashboardService.getDashboard());
    }

    @GetMapping("/donations/monthly")
    @PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
    public ResponseEntity<List<MonthlyDonationResponse>> getMonthlyDonations(
        @RequestParam(required = false)
        @Min(value = 2000, message = "Year must be 2000 or later")
        @Max(value = 2100, message = "Year must not exceed 2100")
        Integer year
    ) {
        return ResponseEntity.ok(dashboardService.getMonthlyDonationReport(year));
    }
}
