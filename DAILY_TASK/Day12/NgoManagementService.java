package Day12;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class NgoManagementService {
    private final List<Donation> donations = new ArrayList<>();
    private final List<VolunteerAssignment> assignments = new ArrayList<>();
    private final List<NgoEvent> events;
    private int nextDonationId = 1;
    private int nextAssignmentId = 1;

    public NgoManagementService() {
        LocalDate today = LocalDate.now();
        List<NgoEvent> availableEvents = new ArrayList<>();
        availableEvents.add(new NgoEvent(
                1, "Community Garden Day", "Riverside Park", today.plusDays(7), 5));
        availableEvents.add(new NgoEvent(
                2, "Community Food Drive", "Central Community Hall", today.plusDays(14), 3));
        this.events = Collections.unmodifiableList(availableEvents);
    }

    public Donation recordDonation(
            Donor donor, BigDecimal amount, String campaign, String paymentMethod) {
        Objects.requireNonNull(donor, "Donor must not be null");
        Donation donation = new Donation(
                nextDonationId, donor, amount, LocalDate.now(), campaign, paymentMethod);
        donations.add(donation);
        nextDonationId++;
        return donation;
    }

    public VolunteerAssignment registerVolunteer(
            Volunteer volunteer, int eventId, String role, BigDecimal hours) {
        Objects.requireNonNull(volunteer, "Volunteer must not be null");
        NgoEvent event = findEvent(eventId);
        for (VolunteerAssignment assignment : assignments) {
            boolean sameEvent = assignment.getEvent().getId() == eventId;
            boolean sameVolunteer = assignment.getVolunteer().getEmail()
                    .equalsIgnoreCase(volunteer.getEmail());
            if (sameEvent && sameVolunteer) {
                throw new IllegalArgumentException(
                        "This volunteer is already registered for the event");
            }
        }
        long registrations = assignments.stream()
                .filter(assignment -> assignment.getEvent().getId() == eventId)
                .count();
        if (registrations >= event.getCapacity()) {
            throw new IllegalArgumentException("The event has reached its volunteer capacity");
        }

        VolunteerAssignment assignment = new VolunteerAssignment(
                nextAssignmentId, volunteer, event, role, hours);
        assignments.add(assignment);
        nextAssignmentId++;
        return assignment;
    }

    public List<NgoEvent> getEvents() {
        return events;
    }

    public List<Donation> getDonations() {
        return Collections.unmodifiableList(new ArrayList<>(donations));
    }

    public List<VolunteerAssignment> getAssignments() {
        return Collections.unmodifiableList(new ArrayList<>(assignments));
    }

    public BigDecimal getDonationTotal() {
        return donations.stream()
                .map(Donation::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private NgoEvent findEvent(int eventId) {
        return events.stream()
                .filter(event -> event.getId() == eventId)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Event ID was not found"));
    }
}
