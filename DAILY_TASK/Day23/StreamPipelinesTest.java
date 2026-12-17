package Day23;

import Day23.OrderModels.Customer;
import Day23.OrderModels.CustomerSpend;
import Day23.OrderModels.MonthlySummary;
import Day23.OrderModels.Order;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class StreamPipelinesTest {
    private StreamPipelinesTest() {
    }

    public static void main(String[] args) {
        List<Customer> customers = OrderDataset.customers();
        List<Order> orders = OrderDataset.orders();

        verifyInitialCopilotBugs(customers, orders);
        verifyCorrectedPipeline1(orders);
        verifyCorrectedPipeline2(customers, orders);
        verifyCorrectedPipeline3(orders);

        System.out.println("All 3 corrected stream pipelines matched known answers, "
                + "and all 3 initial Copilot errors were reproduced.");
    }

    private static void verifyInitialCopilotBugs(
            List<Customer> customers,
            List<Order> orders) {
        Map<String, Double> buggyRevenue =
                InitialCopilotStreamPipelines.netRevenueByCategory(orders);
        check(buggyRevenue.get("Books") == 4800.00
                        && buggyRevenue.get("Electronics") == 8500.00
                        && buggyRevenue.get("Home") == 3600.00,
                "Initial Pipeline 1 should reproduce un-discounted + RETURNED overcount");

        List<CustomerSpend> buggyTop =
                InitialCopilotStreamPipelines.topCustomersBySpend(customers, orders, 5);
        check(buggyTop.size() == 5
                        && buggyTop.get(1).recognizedOrderCount() == 2
                        && buggyTop.get(4).totalNetSpend() == 0.00,
                "Initial Pipeline 2 should reproduce inflated order count and zero-spend leak");

        Map<YearMonth, MonthlySummary> buggyMonthly =
                InitialCopilotStreamPipelines.monthlySummaries(orders);
        MonthlySummary buggyNov = buggyMonthly.get(YearMonth.of(2026, 11));
        check(buggyNov.totalUnits() == 4
                        && buggyNov.distinctProductsSorted().equals(List.of(
                                "Desk Lamp", "Laptop Stand", "Desk Lamp", "Clean Code Book")),
                "Initial Pipeline 3 should reproduce line-item count and duplicate/unsorted products");
    }

    private static void verifyCorrectedPipeline1(List<Order> orders) {
        Map<String, Double> actual = StreamPipelines.netRevenueByCategory(orders);
        check(List.copyOf(actual.keySet()).equals(List.of("Books", "Electronics", "Home")),
                "Pipeline 1 keys must be sorted alphabetically: " + actual.keySet());
        check(actual.get("Books") == 2320.00,
                "Expected Books=2320.00 but got " + actual.get("Books"));
        check(actual.get("Electronics") == 8200.00,
                "Expected Electronics=8200.00 but got " + actual.get("Electronics"));
        check(actual.get("Home") == 3000.00,
                "Expected Home=3000.00 but got " + actual.get("Home"));
    }

    private static void verifyCorrectedPipeline2(
            List<Customer> customers,
            List<Order> orders) {
        List<CustomerSpend> top3 = StreamPipelines.topCustomersBySpend(customers, orders, 3);
        List<CustomerSpend> expectedTop3 = List.of(
                new CustomerSpend("C1", "Asha Nair", 2, 7420.00),
                new CustomerSpend("C3", "Meera Shah", 1, 2700.00),
                new CustomerSpend("C2", "Ravi Kumar", 1, 1800.00));
        check(top3.equals(expectedTop3),
                "Expected top 3 " + expectedTop3 + " but got " + top3);

        List<CustomerSpend> allRecognized =
                StreamPipelines.topCustomersBySpend(customers, orders, 10);
        check(allRecognized.size() == 4
                        && allRecognized.get(3).equals(
                                new CustomerSpend("C4", "Nitin Rao", 1, 1600.00)),
                "Zero-spend customer C5 must be excluded when limit exceeds active customers");
    }

    private static void verifyCorrectedPipeline3(List<Order> orders) {
        Map<YearMonth, MonthlySummary> actual = StreamPipelines.monthlySummaries(orders);
        List<YearMonth> months = new ArrayList<>(actual.keySet());
        check(months.equals(List.of(YearMonth.of(2026, 10), YearMonth.of(2026, 11))),
                "Months must be ordered chronologically: " + months);

        MonthlySummary oct = actual.get(YearMonth.of(2026, 10));
        check(oct.equals(new MonthlySummary(
                        YearMonth.of(2026, 10),
                        2,
                        4,
                        7420.00,
                        List.of("Clean Code Book", "Laptop Stand", "Mechanical Keyboard"))),
                "Unexpected October summary: " + oct);

        MonthlySummary nov = actual.get(YearMonth.of(2026, 11));
        check(nov.equals(new MonthlySummary(
                        YearMonth.of(2026, 11),
                        3,
                        6,
                        6100.00,
                        List.of("Clean Code Book", "Desk Lamp", "Laptop Stand"))),
                "Unexpected November summary: " + nov);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
