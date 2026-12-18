package com.ngo.service;

import com.ngo.dto.response.DashboardResponse;
import com.ngo.dto.response.MonthlyDonationResponse;
import com.ngo.model.DonationStatus;
import com.ngo.model.Donation;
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
        List<Donation> donations = List.of(
            donation(BigDecimal.valueOf(250), LocalDateTime.of(2026, 1, 10, 0, 0)),
            donation(BigDecimal.valueOf(250), LocalDateTime.of(2026, 1, 11, 0, 0)),
            donation(BigDecimal.valueOf(250), LocalDateTime.of(2026, 1, 12, 0, 0))
        );
        when(donationRepository.findByStatus(DonationStatus.CONFIRMED))
            .thenReturn(donations);
        when(volunteerRepository.countByApprovalStatus(
            VolunteerApplicationStatus.APPROVED
        )).thenReturn(5L);
        when(eventRepository.countByEventDateGreaterThanEqualAndStatusIn(
            any(LocalDateTime.class),
            eq(List.of(EventStatus.OPEN, EventStatus.FULL))
        )).thenReturn(2L);
        when(eventRepository.countByStatus(EventStatus.COMPLETED)).thenReturn(4L);
        when(donationRepository.findByStatusAndDateRange(
            eq(DonationStatus.CONFIRMED),
            any(LocalDateTime.class),
            any(LocalDateTime.class)
        )).thenReturn(donations);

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
        when(donationRepository.findByStatus(DonationStatus.CONFIRMED))
            .thenReturn(List.of());
        when(volunteerRepository.countByApprovalStatus(
            VolunteerApplicationStatus.APPROVED
        )).thenReturn(0L);
        when(eventRepository.countByEventDateGreaterThanEqualAndStatusIn(
            any(LocalDateTime.class),
            any()
        )).thenReturn(0L);
        when(eventRepository.countByStatus(EventStatus.COMPLETED)).thenReturn(0L);
        when(donationRepository.findByStatusAndDateRange(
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
        when(donationRepository.findByStatusAndDateRange(
            DonationStatus.CONFIRMED,
            LocalDateTime.of(2026, 1, 1, 0, 0),
            LocalDateTime.of(2027, 1, 1, 0, 0)
        )).thenReturn(List.of(
            donation(BigDecimal.valueOf(300), LocalDateTime.of(2026, 3, 1, 0, 0)),
            donation(BigDecimal.valueOf(300), LocalDateTime.of(2026, 3, 2, 0, 0)),
            donation(BigDecimal.valueOf(300), LocalDateTime.of(2026, 3, 3, 0, 0)),
            donation(BigDecimal.valueOf(300), LocalDateTime.of(2026, 3, 4, 0, 0))
        ));

        List<MonthlyDonationResponse> response =
            dashboardService.getMonthlyDonationReport(2026);

        assertThat(response).containsExactly(
            new MonthlyDonationResponse(2026, 3, BigDecimal.valueOf(1200), 4)
        );
    }

    private Donation donation(BigDecimal amount, LocalDateTime donatedAt) {
        return new Donation(
            null,
            null,
            amount,
            DonationStatus.CONFIRMED,
            donatedAt
        );
    }
}
