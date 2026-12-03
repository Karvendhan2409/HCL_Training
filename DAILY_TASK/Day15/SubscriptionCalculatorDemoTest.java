package Day15;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.Optional;

public class SubscriptionCalculatorDemoTest {
    public static void main(String[] args) {
        verifyExpiryAndGraceCalculations();
        verifyOptionalLookup();
        verifyTimeZoneConversions();
        System.out.println("Subscription calculator checks passed.");
    }

    private static void verifyExpiryAndGraceCalculations() {
        Subscription leapYearSubscription = new Subscription(
                "LEAP", "Leap plan", LocalDate.of(2024, 1, 31), 1);
        check(leapYearSubscription.getExpiryDate().equals(LocalDate.of(2024, 2, 29)),
                "Monthly expiry should clamp to leap-year month end");
        check(leapYearSubscription.daysUntilExpiry(LocalDate.of(2024, 1, 31)) == 29,
                "Days until expiry should use calendar days");
        check(leapYearSubscription.getStatus(LocalDate.of(2024, 2, 29), 7)
                        == SubscriptionStatus.ACTIVE,
                "The expiry date should remain active");
        check(leapYearSubscription.getStatus(LocalDate.of(2024, 3, 7), 7)
                        == SubscriptionStatus.GRACE_PERIOD,
                "The final day of grace should be included");
        check(leapYearSubscription.getStatus(LocalDate.of(2024, 3, 8), 7)
                        == SubscriptionStatus.EXPIRED,
                "A subscription should expire after its grace period");

        Subscription nonLeapYearSubscription = new Subscription(
                "NON-LEAP", "Monthly plan", LocalDate.of(2025, 1, 31), 1);
        check(nonLeapYearSubscription.getExpiryDate().equals(LocalDate.of(2025, 2, 28)),
                "Monthly expiry should clamp to non-leap-year month end");
    }

    private static void verifyOptionalLookup() {
        SubscriptionLookupService service = new SubscriptionLookupService();
        Subscription subscription = new Subscription(
                "SUB-1", "Monthly", LocalDate.of(2026, 1, 1), 1);
        service.add(subscription);
        Optional<Subscription> found = service.findById("SUB-1");
        check(found.isPresent() && found.get() == subscription,
                "A stored subscription should be returned as present");
        check(!service.findById("MISSING").isPresent(),
                "An unknown subscription should return Optional.empty");

        try {
            service.getRequired("MISSING");
        } catch (SubscriptionNotFoundException exception) {
            check(exception.getMessage().contains("MISSING"),
                    "Not-found exception should identify the missing ID");
            return;
        }
        throw new AssertionError("Required lookup should throw the custom exception");
    }

    private static void verifyTimeZoneConversions() {
        Instant instant = Instant.parse("2026-12-03T08:30:00Z");
        ZonedDateTime utc = TimeZoneConversions.toUtc(instant);
        ZonedDateTime ist = TimeZoneConversions.toIst(utc);
        check(utc.getOffset().equals(ZoneOffset.UTC), "UTC conversion should use UTC offset");
        check(ist.toInstant().equals(instant),
                "IST conversion should preserve the original instant");
        check(ist.getHour() == 14 && ist.getMinute() == 0,
                "IST should be 5 hours 30 minutes ahead of UTC");
        check(TimeZoneConversions.toUtc(ist).equals(utc),
                "Converting IST back to UTC should preserve the zoned instant");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
