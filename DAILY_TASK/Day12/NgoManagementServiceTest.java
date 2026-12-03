package Day12;

import java.math.BigDecimal;
import java.util.List;

public class NgoManagementServiceTest {
    public static void main(String[] args) {
        verifyDonationFlow();
        verifyVolunteerRegistrationFlow();
        System.out.println("NGO management checks passed.");
    }

    private static void verifyDonationFlow() {
        NgoManagementService service = new NgoManagementService();
        Donor donor = new Donor("  Asha Rao  ", "asha@example.com", "555-0101");
        Donation donation = service.recordDonation(
                donor, new BigDecimal("125.50"), "Food Relief", "Cash");

        check(donation.getDonor().getName().equals("Asha Rao"), "Donor name should be trimmed");
        check(service.getDonationTotal().compareTo(new BigDecimal("125.50")) == 0,
                "Donation total should include recorded donation");
        expectFailure(IllegalArgumentException.class,
                () -> service.recordDonation(
                        donor, BigDecimal.ZERO, null, "Cash"),
                "Zero-value donations must be rejected");
        expectFailure(UnsupportedOperationException.class,
                () -> service.getDonations().clear(),
                "Donation snapshots must not be mutable");
    }

    private static void verifyVolunteerRegistrationFlow() {
        NgoManagementService service = new NgoManagementService();
        Volunteer volunteer = new Volunteer("Mina Shah", "mina@example.com", "555-0102");
        NgoEvent event = service.getEvents().get(0);
        service.registerVolunteer(volunteer, event.getId(), "Coordinator", new BigDecimal("3"));
        expectFailure(IllegalArgumentException.class,
                () -> service.registerVolunteer(
                        new Volunteer("Mina Again", "MINA@example.com", "555-0199"),
                        event.getId(),
                        "Setup",
                        BigDecimal.ONE),
                "A volunteer must not be registered twice for one event");
        expectFailure(IllegalArgumentException.class,
                () -> service.registerVolunteer(
                        volunteer, 999, "Coordinator", BigDecimal.ONE),
                "Unknown events must be rejected");

        NgoEvent limitedEvent = service.getEvents().get(1);
        for (int i = 0; i < limitedEvent.getCapacity(); i++) {
            service.registerVolunteer(
                    new Volunteer("Volunteer " + i, "volunteer" + i + "@example.com", "555-0100"),
                    limitedEvent.getId(),
                    "Helper",
                    BigDecimal.ONE);
        }
        expectFailure(IllegalArgumentException.class,
                () -> service.registerVolunteer(
                        new Volunteer("Extra Volunteer", "extra@example.com", "555-0103"),
                        limitedEvent.getId(),
                        "Helper",
                        BigDecimal.ONE),
                "Registrations beyond event capacity must be rejected");
        List<VolunteerAssignment> assignments = service.getAssignments();
        check(assignments.size() == 4, "Valid registrations should be recorded");
    }

    private static void expectFailure(
            Class<? extends RuntimeException> expected, Runnable operation, String message) {
        try {
            operation.run();
        } catch (RuntimeException exception) {
            if (expected.isInstance(exception)) {
                return;
            }
            throw new AssertionError(message + ": unexpected exception", exception);
        }
        throw new AssertionError(message + ": no exception was thrown");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
