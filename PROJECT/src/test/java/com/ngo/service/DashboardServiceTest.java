package com.ngo.service;

import com.ngo.dto.response.DashboardResponse;
import com.ngo.dto.response.MonthlyDonationResponse;
import com.ngo.model.DonationStatus;
import com.ngo.model.EventStatus;
import com.ngo.model.VolunteerApplicationStatus;
import com.ngo.repository.DonationRepository;
import com.ngo.repository.EventRepository;
import com.ngo.repository.VolunteerRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private DonationRepository donationRepository;

    @Mock
    private VolunteerRepository volunteerRepository;

    @Mock
    private EventRepository eventRepository;

    private DashboardServiceImpl dashboardService;

    @BeforeEach
    void setUp() {
        dashboardService = new DashboardServiceImpl(
            donationRepository,
            volunteerRepository,
            eventRepository
        );
    }

    @Test
    void calculatesDashboardSummary() {
        when(donationRepository.sumByStatus(DonationStatus.CONFIRMED))
            .thenReturn(BigDecimal.valueOf(750));
        when(donationRepository.countByStatus(DonationStatus.CONFIRMED)).thenReturn(3L);
        when(volunteerRepository.countByApprovalStatus(
            VolunteerApplicationStatus.APPROVED
        )).thenReturn(5L);
        when(eventRepository.countByEventDateGreaterThanEqualAndStatusIn(
            any(LocalDateTime.class),
            eq(List.of(EventStatus.OPEN, EventStatus.FULL))
        )).thenReturn(2L);
        when(eventRepository.countByStatus(EventStatus.COMPLETED)).thenReturn(4L);
        when(donationRepository.summarizeMonthly(
            eq(DonationStatus.CONFIRMED),
            any(LocalDateTime.class),
            any(LocalDateTime.class)
        )).thenReturn(List.<Object[]>of(
            new Object[]{2026, 1, BigDecimal.valueOf(750), 3L}
        ));

        DashboardResponse response = dashboardService.getDashboard();

        assertThat(response.confirmedDonationTotal()).isEqualByComparingTo("750");
        assertThat(response.confirmedDonationCount()).isEqualTo(3);
        assertThat(response.averageDonationAmount()).isEqualByComparingTo("250");
        assertThat(response.approvedVolunteerCount()).isEqualTo(5);
        assertThat(response.upcomingEventCount()).isEqualTo(2);
        assertThat(response.completedEventCount()).isEqualTo(4);
        assertThat(response.monthlyDonations()).hasSize(1);
    }

    @Test
    void returnsZeroAverageWithoutConfirmedDonations() {
        when(donationRepository.sumByStatus(DonationStatus.CONFIRMED))
            .thenReturn(BigDecimal.ZERO);
        when(donationRepository.countByStatus(DonationStatus.CONFIRMED)).thenReturn(0L);
        when(volunteerRepository.countByApprovalStatus(
            VolunteerApplicationStatus.APPROVED
        )).thenReturn(0L);
        when(eventRepository.countByEventDateGreaterThanEqualAndStatusIn(
            any(LocalDateTime.class),
            any()
        )).thenReturn(0L);
        when(eventRepository.countByStatus(EventStatus.COMPLETED)).thenReturn(0L);
        when(donationRepository.summarizeMonthly(
            eq(DonationStatus.CONFIRMED),
            any(LocalDateTime.class),
            any(LocalDateTime.class)
        )).thenReturn(List.of());

        DashboardResponse response = dashboardService.getDashboard();

        assertThat(response.averageDonationAmount()).isEqualByComparingTo("0");
        assertThat(response.monthlyDonations()).isEmpty();
    }

    @Test
    void mapsMonthlyDonationRows() {
        when(donationRepository.summarizeMonthly(
            DonationStatus.CONFIRMED,
            LocalDateTime.of(2026, 1, 1, 0, 0),
            LocalDateTime.of(2027, 1, 1, 0, 0)
        )).thenReturn(List.<Object[]>of(
            new Object[]{2026, 3, BigDecimal.valueOf(1200), 4L}
        ));

        List<MonthlyDonationResponse> response =
            dashboardService.getMonthlyDonationReport(2026);

        assertThat(response).containsExactly(
            new MonthlyDonationResponse(2026, 3, BigDecimal.valueOf(1200), 4)
        );
    }
}
