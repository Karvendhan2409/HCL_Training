package com.ngo.service;

import com.ngo.dto.response.DashboardResponse;
import com.ngo.dto.response.MonthlyDonationResponse;
import com.ngo.model.DonationStatus;
import com.ngo.model.EventStatus;
import com.ngo.model.VolunteerApplicationStatus;
import com.ngo.repository.DonationRepository;
import com.ngo.repository.EventRepository;
import com.ngo.repository.VolunteerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
public class DashboardServiceImpl implements DashboardService {

    private static final List<EventStatus> UPCOMING_EVENT_STATUSES =
        List.of(EventStatus.OPEN, EventStatus.FULL);

    private final DonationRepository donationRepository;
    private final VolunteerRepository volunteerRepository;
    private final EventRepository eventRepository;

    public DashboardServiceImpl(
        DonationRepository donationRepository,
        VolunteerRepository volunteerRepository,
        EventRepository eventRepository
    ) {
        this.donationRepository = donationRepository;
        this.volunteerRepository = volunteerRepository;
        this.eventRepository = eventRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public DashboardResponse getDashboard() {
        BigDecimal total = donationRepository.sumByStatus(DonationStatus.CONFIRMED);
        long donationCount = donationRepository.countByStatus(DonationStatus.CONFIRMED);
        BigDecimal average = donationCount == 0
            ? BigDecimal.ZERO
            : total.divide(BigDecimal.valueOf(donationCount), 2, RoundingMode.HALF_UP);

        return new DashboardResponse(
            total,
            donationCount,
            average,
            volunteerRepository.countByApprovalStatus(
                VolunteerApplicationStatus.APPROVED
            ),
            eventRepository.countByEventDateGreaterThanEqualAndStatusIn(
                LocalDateTime.now(),
                UPCOMING_EVENT_STATUSES
            ),
            eventRepository.countByStatus(EventStatus.COMPLETED),
            getMonthlyDonationReport(Year.now().getValue())
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<MonthlyDonationResponse> getMonthlyDonationReport(Integer year) {
        int reportYear = year == null ? Year.now().getValue() : year;
        LocalDateTime start = LocalDateTime.of(reportYear, 1, 1, 0, 0);
        LocalDateTime end = start.plusYears(1);

        return donationRepository.summarizeMonthly(
            DonationStatus.CONFIRMED,
            start,
            end
        ).stream()
            .map(row -> new MonthlyDonationResponse(
                ((Number) row[0]).intValue(),
                ((Number) row[1]).intValue(),
                (BigDecimal) row[2],
                ((Number) row[3]).longValue()
            ))
            .toList();
    }
}
