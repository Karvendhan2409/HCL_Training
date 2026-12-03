package Day15;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class SubscriptionCalculatorDemo {
    private static final int GRACE_PERIOD_DAYS = 7;
    private static final LocalDate AS_OF_DATE = LocalDate.of(2026, 12, 3);

    public static void main(String[] args) {
        SubscriptionLookupService lookupService = new SubscriptionLookupService();
        lookupService.add(new Subscription(
                "SUB-1001", "Annual Support", LocalDate.of(2026, 3, 3), 12));
        lookupService.add(new Subscription(
                "SUB-1002", "Monthly Access", LocalDate.of(2026, 10, 31), 1));

        printSubscription(lookupService.getRequired("SUB-1001"));
        printSubscription(lookupService.getRequired("SUB-1002"));

        try {
            lookupService.getRequired("SUB-404");
        } catch (SubscriptionNotFoundException exception) {
            System.out.println("\nLookup example: " + exception.getMessage());
        }

        printTimeZoneConversions(Instant.parse("2026-12-03T08:30:00Z"));
    }

    private static void printSubscription(Subscription subscription) {
        long daysUntilExpiry = subscription.daysUntilExpiry(AS_OF_DATE);
        long daysUntilGraceEnd = subscription.daysUntilGraceEnd(
                AS_OF_DATE, GRACE_PERIOD_DAYS);
        System.out.println("\n" + subscription.getId() + " - " + subscription.getPlanName());
        System.out.println("Start date: " + subscription.getStartDate());
        System.out.println("Expiry date: " + subscription.getExpiryDate());
        System.out.println("Days remaining: " + daysUntilExpiry);
        System.out.println("Grace period ends: "
                + subscription.getGracePeriodEndDate(GRACE_PERIOD_DAYS));
        System.out.println("Days until grace period ends: " + daysUntilGraceEnd);
        System.out.println("Status on " + AS_OF_DATE + ": "
                + subscription.getStatus(AS_OF_DATE, GRACE_PERIOD_DAYS));
    }

    private static void printTimeZoneConversions(Instant instant) {
        ZonedDateTime utc = TimeZoneConversions.toUtc(instant);
        ZonedDateTime ist = TimeZoneConversions.toIst(utc);
        System.out.println("\nSame instant in different time zones:");
        System.out.println("UTC: " + utc);
        System.out.println("IST: " + ist);
    }
}

enum SubscriptionStatus {
    ACTIVE,
    GRACE_PERIOD,
    EXPIRED
}

final class Subscription {
    private final String id;
    private final String planName;
    private final LocalDate startDate;
    private final int billingMonths;

    Subscription(String id, String planName, LocalDate startDate, int billingMonths) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Subscription ID must not be blank");
        }
        if (planName == null || planName.isBlank()) {
            throw new IllegalArgumentException("Plan name must not be blank");
        }
        if (startDate == null) {
            throw new IllegalArgumentException("Start date must not be null");
        }
        if (billingMonths <= 0) {
            throw new IllegalArgumentException("Billing months must be positive");
        }
        this.id = id.trim();
        this.planName = planName.trim();
        this.startDate = startDate;
        this.billingMonths = billingMonths;
    }

    String getId() {
        return id;
    }

    String getPlanName() {
        return planName;
    }

    LocalDate getStartDate() {
        return startDate;
    }

    int getBillingMonths() {
        return billingMonths;
    }

    LocalDate getExpiryDate() {
        return startDate.plusMonths(billingMonths);
    }

    long daysUntilExpiry(LocalDate asOfDate) {
        return ChronoUnit.DAYS.between(requireDate(asOfDate), getExpiryDate());
    }

    LocalDate getGracePeriodEndDate(int gracePeriodDays) {
        validateGracePeriod(gracePeriodDays);
        return getExpiryDate().plusDays(gracePeriodDays);
    }

    long daysUntilGraceEnd(LocalDate asOfDate, int gracePeriodDays) {
        return ChronoUnit.DAYS.between(
                requireDate(asOfDate), getGracePeriodEndDate(gracePeriodDays));
    }

    SubscriptionStatus getStatus(LocalDate asOfDate, int gracePeriodDays) {
        LocalDate checkedDate = requireDate(asOfDate);
        validateGracePeriod(gracePeriodDays);
        if (!checkedDate.isAfter(getExpiryDate())) {
            return SubscriptionStatus.ACTIVE;
        }
        if (!checkedDate.isAfter(getGracePeriodEndDate(gracePeriodDays))) {
            return SubscriptionStatus.GRACE_PERIOD;
        }
        return SubscriptionStatus.EXPIRED;
    }

    private static LocalDate requireDate(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("As-of date must not be null");
        }
        return date;
    }

    private static void validateGracePeriod(int gracePeriodDays) {
        if (gracePeriodDays < 0) {
            throw new IllegalArgumentException("Grace period must not be negative");
        }
    }
}

final class SubscriptionLookupService {
    private final Map<String, Subscription> subscriptions = new HashMap<>();

    void add(Subscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("Subscription must not be null");
        }
        subscriptions.put(subscription.getId(), subscription);
    }

    Optional<Subscription> findById(String id) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Subscription ID must not be blank");
        }
        return Optional.ofNullable(subscriptions.get(id.trim()));
    }

    Subscription getRequired(String id) {
        return findById(id)
                .orElseThrow(() -> new SubscriptionNotFoundException(id));
    }
}

final class SubscriptionNotFoundException extends RuntimeException {
    private static final long serialVersionUID = 1L;

    SubscriptionNotFoundException(String id) {
        super("Subscription not found: " + id);
    }
}

final class TimeZoneConversions {
    private static final ZoneId IST = ZoneId.of("Asia/Kolkata");

    private TimeZoneConversions() {
    }

    static ZonedDateTime toUtc(Instant instant) {
        return requireInstant(instant).atZone(ZoneOffset.UTC);
    }

    static ZonedDateTime toUtc(ZonedDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Date-time must not be null");
        }
        return dateTime.withZoneSameInstant(ZoneOffset.UTC);
    }

    static ZonedDateTime toIst(ZonedDateTime dateTime) {
        if (dateTime == null) {
            throw new IllegalArgumentException("Date-time must not be null");
        }
        return dateTime.withZoneSameInstant(IST);
    }

    private static Instant requireInstant(Instant instant) {
        if (instant == null) {
            throw new IllegalArgumentException("Instant must not be null");
        }
        return instant;
    }
}
