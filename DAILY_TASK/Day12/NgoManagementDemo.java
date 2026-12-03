package Day12;

import java.math.BigDecimal;
import java.util.List;
import java.util.Scanner;

public class NgoManagementDemo {
    private final Scanner scanner = new Scanner(System.in);
    private final NgoManagementService service = new NgoManagementService();

    public static void main(String[] args) {
        new NgoManagementDemo().run();
    }

    private void run() {
        System.out.println("NGO Donation & Volunteer Management");
        boolean running = true;
        while (running) {
            System.out.println("\n1. Record a donation");
            System.out.println("2. Register a volunteer for an event");
            System.out.println("3. View activity summary");
            System.out.println("0. Exit");
            int choice = readInt("Choose an option: ");

            switch (choice) {
                case 1:
                    recordDonation();
                    break;
                case 2:
                    registerVolunteer();
                    break;
                case 3:
                    printSummary();
                    break;
                case 0:
                    running = false;
                    break;
                default:
                    System.out.println("Please choose 0, 1, 2, or 3.");
            }
        }
        System.out.println("Goodbye.");
    }

    private void recordDonation() {
        System.out.println("\nRecord a donation");
        String donorName = readRequired("Donor name: ");
        String donorEmail = readRequired("Donor email: ");
        String donorPhone = readRequired("Donor phone: ");
        BigDecimal amount = readPositiveAmount("Amount: ");
        String campaign = readOptional("Campaign (leave blank for general donation): ");
        String paymentMethod = readRequired("Payment method (cash, cheque, etc.): ");

        try {
            Donation donation = service.recordDonation(
                    new Donor(donorName, donorEmail, donorPhone),
                    amount,
                    campaign,
                    paymentMethod);
            System.out.println("Donation recorded: " + donation);
        } catch (IllegalArgumentException exception) {
            System.out.println("Unable to record donation: " + exception.getMessage());
        }
    }

    private void registerVolunteer() {
        System.out.println("\nAvailable events");
        for (NgoEvent event : service.getEvents()) {
            System.out.println(event);
        }

        int eventId = readInt("Event ID: ");
        String volunteerName = readRequired("Volunteer name: ");
        String volunteerEmail = readRequired("Volunteer email: ");
        String volunteerPhone = readRequired("Volunteer phone: ");
        String role = readRequired("Volunteer role: ");
        BigDecimal hours = readPositiveAmount("Planned hours: ");

        try {
            VolunteerAssignment assignment = service.registerVolunteer(
                    new Volunteer(volunteerName, volunteerEmail, volunteerPhone),
                    eventId,
                    role,
                    hours);
            System.out.println("Volunteer registered: " + assignment);
        } catch (IllegalArgumentException exception) {
            System.out.println("Unable to register volunteer: " + exception.getMessage());
        }
    }

    private void printSummary() {
        List<Donation> donations = service.getDonations();
        List<VolunteerAssignment> assignments = service.getAssignments();
        System.out.println("\nActivity summary");
        System.out.println("Donation count: " + donations.size());
        System.out.println("Donation total: " + service.getDonationTotal().toPlainString());
        for (Donation donation : donations) {
            System.out.println("- " + donation);
        }
        System.out.println("Volunteer assignments: " + assignments.size());
        for (VolunteerAssignment assignment : assignments) {
            System.out.println("- " + assignment);
        }
    }

    private String readRequired(String prompt) {
        while (true) {
            String value = readOptional(prompt);
            if (!value.isEmpty()) {
                return value;
            }
            System.out.println("A value is required.");
        }
    }

    private String readOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException exception) {
                System.out.println("Enter a whole number.");
            }
        }
    }

    private BigDecimal readPositiveAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            String value = scanner.nextLine().trim();
            try {
                BigDecimal amount = new BigDecimal(value);
                if (amount.signum() > 0) {
                    return amount;
                }
            } catch (NumberFormatException exception) {
                System.out.println("Enter a valid positive number.");
                continue;
            }
            System.out.println("Enter a valid positive number.");
        }
    }
}
