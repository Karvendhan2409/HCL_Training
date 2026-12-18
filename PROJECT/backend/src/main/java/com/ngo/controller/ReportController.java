package com.ngo.controller;

import com.ngo.model.Campaign;
import com.ngo.model.Donation;
import com.ngo.model.Event;
import com.ngo.model.VolunteerProfile;
import com.ngo.repository.CampaignRepository;
import com.ngo.repository.DonationRepository;
import com.ngo.repository.EventRepository;
import com.ngo.repository.VolunteerRepository;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasAnyRole('ADMIN', 'NGO_COORDINATOR')")
public class ReportController {

    private final DonationRepository donationRepository;
    private final VolunteerRepository volunteerRepository;
    private final CampaignRepository campaignRepository;
    private final EventRepository eventRepository;

    public ReportController(
        DonationRepository donationRepository,
        VolunteerRepository volunteerRepository,
        CampaignRepository campaignRepository,
        EventRepository eventRepository
    ) {
        this.donationRepository = donationRepository;
        this.volunteerRepository = volunteerRepository;
        this.campaignRepository = campaignRepository;
        this.eventRepository = eventRepository;
    }

    @GetMapping(value = "/donations.csv", produces = "text/csv")
    @Transactional(readOnly = true)
    public ResponseEntity<String> donations() {
        List<Donation> donations = donationRepository.findAll(
            PageRequest.of(0, 10000, Sort.by(Sort.Direction.DESC, "donatedAt"))
        ).getContent();
        String csv = csv(
            List.of("ID", "Donor", "Email", "Campaign", "Amount", "Status", "Donated At"),
            donations.stream().map(donation -> List.of(
                donation.getId(),
                donation.getDonor().getName(),
                donation.getDonor().getEmail(),
                donation.getCampaign() == null ? "General fund" : donation.getCampaign().getTitle(),
                donation.getAmount(),
                donation.getStatus(),
                donation.getDonatedAt()
            ))
        );
        return csvResponse("donations.csv", csv);
    }

    @GetMapping(value = "/volunteers.csv", produces = "text/csv")
    @Transactional(readOnly = true)
    public ResponseEntity<String> volunteers() {
        List<VolunteerProfile> volunteers = volunteerRepository.findAll(
            PageRequest.of(0, 10000, Sort.by(Sort.Direction.ASC, "user.name"))
        ).getContent();
        String csv = csv(
            List.of("ID", "Name", "Email", "Status", "Skills", "Availability"),
            volunteers.stream().map(volunteer -> List.of(
                volunteer.getId(),
                volunteer.getUser().getName(),
                volunteer.getUser().getEmail(),
                volunteer.getApprovalStatus(),
                volunteer.getSkills().stream()
                    .map(skill -> skill.getName())
                    .sorted()
                    .collect(Collectors.joining("; ")),
                volunteer.getAvailability()
            ))
        );
        return csvResponse("volunteers.csv", csv);
    }

    @GetMapping(value = "/campaigns.csv", produces = "text/csv")
    @Transactional(readOnly = true)
    public ResponseEntity<String> campaigns() {
        List<Campaign> campaigns = campaignRepository.findAll(
            PageRequest.of(0, 10000, Sort.by(Sort.Direction.ASC, "startDate"))
        ).getContent();
        String csv = csv(
            List.of("ID", "Title", "Target", "Start Date", "End Date", "Status", "Created By"),
            campaigns.stream().map(campaign -> List.of(
                campaign.getId(),
                campaign.getTitle(),
                campaign.getTargetAmount(),
                campaign.getStartDate(),
                campaign.getEndDate(),
                campaign.getStatus(),
                campaign.getCreatedBy().getName()
            ))
        );
        return csvResponse("campaigns.csv", csv);
    }

    @GetMapping(value = "/events.csv", produces = "text/csv")
    @Transactional(readOnly = true)
    public ResponseEntity<String> events() {
        List<Event> events = eventRepository.findAll(
            PageRequest.of(0, 10000, Sort.by(Sort.Direction.ASC, "eventDate"))
        ).getContent();
        String csv = csv(
            List.of("ID", "Title", "Location", "Date", "Capacity", "Status", "Coordinator"),
            events.stream().map(event -> List.of(
                event.getId(),
                event.getTitle(),
                event.getLocation(),
                event.getEventDate(),
                event.getCapacity(),
                event.getStatus(),
                event.getCoordinator().getName()
            ))
        );
        return csvResponse("events.csv", csv);
    }

    private ResponseEntity<String> csvResponse(String filename, String csv) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(new MediaType("text", "csv"));
        headers.setContentDisposition(
            ContentDisposition.attachment().filename(filename).build()
        );
        return ResponseEntity.ok().headers(headers).body(csv);
    }

    private String csv(List<?> headers, java.util.stream.Stream<List<?>> rows) {
        StringBuilder output = new StringBuilder();
        output.append(headers.stream().map(this::escapeCsv).collect(Collectors.joining(",")));
        output.append('\n');
        rows.forEach(row -> {
            output.append(row.stream().map(this::escapeCsv).collect(Collectors.joining(",")));
            output.append('\n');
        });
        return output.toString();
    }

    private String escapeCsv(Object value) {
        if (value == null) {
            return "";
        }
        String text = value.toString();
        if (text.contains(",") || text.contains("\"") || text.contains("\n")) {
            return "\"" + text.replace("\"", "\"\"") + "\"";
        }
        return text;
    }
}
