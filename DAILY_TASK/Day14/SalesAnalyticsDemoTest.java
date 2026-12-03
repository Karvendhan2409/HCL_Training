package Day14;

import java.util.List;
import java.util.Map;

public class SalesAnalyticsDemoTest {
    public static void main(String[] args) {
        List<Order> orders = SalesAnalyticsDemo.createOrders();
        check(orders.size() == 1000, "The generated dataset must contain 1,000 orders");

        Map<String, Double> categoryRevenue = SalesAnalyticsDemo.revenueByCategory(orders);
        check(categoryRevenue.keySet().equals(
                        java.util.Set.of("Books", "Electronics", "Grocery", "Home")),
                "Revenue should be grouped across all product categories");
        check(categoryRevenue.values().stream().allMatch(SalesAnalyticsDemoTest::isPositive),
                "Category revenue should be positive");

        List<Map.Entry<String, Double>> topCustomers = SalesAnalyticsDemo.topCustomers(orders);
        check(topCustomers.size() == 3, "Exactly three top customers should be returned");
        check(topCustomers.get(0).getValue() >= topCustomers.get(1).getValue()
                        && topCustomers.get(1).getValue() >= topCustomers.get(2).getValue(),
                "Top customers should be sorted by descending revenue");

        Map<OrderStatus, List<Order>> ordersByStatus =
                SalesAnalyticsDemo.partitionByStatus(orders);
        int groupedOrderCount = ordersByStatus.values().stream()
                .mapToInt(List::size)
                .sum();
        check(groupedOrderCount == orders.size(),
                "Status grouping must retain every order exactly once");
        check(SalesAnalyticsDemo.averageBasketSize(orders) >= 1
                        && SalesAnalyticsDemo.averageBasketSize(orders) <= 5,
                "Average basket size should reflect the generated baskets");
        check(SalesAnalyticsDemo.commaJoinedProducts(orders.get(0)).contains(", "),
                "Product names should be comma-joined");

        check(SalesAnalyticsDemo.sequentialCpuHeavyMap(orders)
                        == SalesAnalyticsDemo.parallelCpuHeavyMap(orders),
                "Sequential and parallel CPU maps must produce equal results");

        System.out.println("Sales analytics checks passed.");
    }

    private static boolean isPositive(double value) {
        return value > 0;
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
