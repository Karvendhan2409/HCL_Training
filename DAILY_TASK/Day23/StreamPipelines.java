package Day23;

import Day23.OrderModels.Customer;
import Day23.OrderModels.CustomerSpend;
import Day23.OrderModels.MonthlySummary;
import Day23.OrderModels.Order;
import Day23.OrderModels.OrderItem;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Verified and corrected Java 21 stream pipelines for Day 23.
 */
public final class StreamPipelines {
    private StreamPipelines() {
    }

    /**
     * Pipeline 1: Recognized net revenue by product category, sorted
     * alphabetically and rounded to 2 decimal places.
     */
    public static Map<String, Double> netRevenueByCategory(List<Order> orders) {
        record CategoryLine(String category, double netAmount) {
        }

        return orders.stream()
                .filter(order -> order.status().isRecognized())
                .flatMap(order -> order.items().stream()
                        .map(item -> new CategoryLine(
                                item.product().category(),
                                item.grossTotal() * order.discountFactor())))
                .collect(Collectors.groupingBy(
                        CategoryLine::category,
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.summingDouble(CategoryLine::netAmount),
                                OrderModels::roundToTwoDecimals)));
    }

    /**
     * Pipeline 2: Top N customers by recognized net spend, excluding customers
     * with zero recognized spend, breaking ties alphabetically by customer name.
     */
    public static List<CustomerSpend> topCustomersBySpend(
            List<Customer> customers,
            List<Order> orders,
            int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be positive");
        }

        Map<String, List<Order>> recognizedOrdersByCustomer = orders.stream()
                .filter(order -> order.status().isRecognized())
                .collect(Collectors.groupingBy(order -> order.customer().customerId()));

        return customers.stream()
                .map(customer -> toCustomerSpend(
                        customer,
                        recognizedOrdersByCustomer.getOrDefault(
                                customer.customerId(), List.of())))
                .filter(spend -> spend.recognizedOrderCount() > 0 && spend.totalNetSpend() > 0)
                .sorted(Comparator.comparingDouble(CustomerSpend::totalNetSpend)
                        .reversed()
                        .thenComparing(CustomerSpend::customerName))
                .limit(limit)
                .toList();
    }

    private static CustomerSpend toCustomerSpend(
            Customer customer,
            List<Order> recognizedOrders) {
        double totalNet = recognizedOrders.stream()
                .mapToDouble(Order::netTotal)
                .sum();
        return new CustomerSpend(
                customer.customerId(),
                customer.customerName(),
                recognizedOrders.size(),
                OrderModels.roundToTwoDecimals(totalNet));
    }

    /**
     * Pipeline 3: Chronological monthly summary of recognized orders with order
     * counts, total item units, net revenue, and sorted distinct product names.
     */
    public static Map<YearMonth, MonthlySummary> monthlySummaries(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.status().isRecognized())
                .collect(Collectors.groupingBy(
                        order -> YearMonth.from(order.orderDate()),
                        TreeMap::new,
                        Collectors.collectingAndThen(
                                Collectors.toList(),
                                monthOrders -> summarizeMonth(
                                        YearMonth.from(monthOrders.get(0).orderDate()),
                                        monthOrders))));
    }

    private static MonthlySummary summarizeMonth(
            YearMonth month,
            List<Order> monthOrders) {
        int totalUnits = monthOrders.stream()
                .flatMap(order -> order.items().stream())
                .mapToInt(OrderItem::quantity)
                .sum();
        double netRevenue = monthOrders.stream()
                .mapToDouble(Order::netTotal)
                .sum();
        List<String> distinctProducts = monthOrders.stream()
                .flatMap(order -> order.items().stream())
                .map(item -> item.product().productName())
                .distinct()
                .sorted()
                .toList();
        return new MonthlySummary(
                month,
                monthOrders.size(),
                totalUnits,
                OrderModels.roundToTwoDecimals(netRevenue),
                distinctProducts);
    }
}
