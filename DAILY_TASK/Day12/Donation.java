package Day12;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class Donation {
    private final int id;
    private final Donor donor;
    private final BigDecimal amount;
    private final LocalDate donationDate;
    private final String campaign;
    private final String paymentMethod;

    public Donation(
            int id,
            Donor donor,
            BigDecimal amount,
            LocalDate donationDate,
            String campaign,
            String paymentMethod) {
        if (id <= 0) {
            throw new IllegalArgumentException("Donation ID must be positive");
        }
        this.donor = Objects.requireNonNull(donor, "Donor must not be null");
        this.amount = Objects.requireNonNull(amount, "Donation amount must not be null");
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Donation amount must be positive");
        }
        this.donationDate = Objects.requireNonNull(donationDate, "Donation date must not be null");
        this.paymentMethod = Validation.requireText(paymentMethod, "Payment method");
        this.id = id;
        this.campaign = campaign == null || campaign.trim().isEmpty()
                ? "General"
                : campaign.trim();
    }

    public int getId() {
        return id;
    }

    public Donor getDonor() {
        return donor;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDate getDonationDate() {
        return donationDate;
    }

    public String getCampaign() {
        return campaign;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    @Override
    public String toString() {
        return String.format(
                "#%d | %s | %s | %s | %s | %s",
                id, donor.getName(), amount.toPlainString(), donationDate, campaign, paymentMethod);
    }
}
