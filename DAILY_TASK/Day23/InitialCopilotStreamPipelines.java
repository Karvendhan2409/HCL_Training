package Day23;

import Day23.OrderModels.Customer;
import Day23.OrderModels.CustomerSpend;
import Day23.OrderModels.MonthlySummary;
import Day23.OrderModels.Order;
import Day23.OrderModels.OrderItem;
import Day23.OrderModels.OrderStatus;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.stream.Collectors;

/**
 * Preserves the initial Copilot-generated stream pipelines before verification
 * against the known-answer dataset so each observed defect is reproducible.
 */
public final class InitialCopilotStreamPipelines {
    private InitialCopilotStreamPipelines() {
    }

    // Bug 1: Only excludes CANCELLED (leaves RETURNED included) and ignores
    // order-level discountPercent when summing line items.
    public static Map<String, Double> netRevenueByCategory(List<Order> orders) {
        return orders.stream()
                .filter(order -> order.status() != OrderStatus.CANCELLED)
                .flatMap(order -> order.items().stream())
                .collect(Collectors.groupingBy(
                        item -> item.product().category(),
                        TreeMap::new,
                        Collectors.summingDouble(OrderItem::grossTotal)));
    }

    // Bug 2: Groups all orders before filtering out CANCELLED/RETURNED so
    // recognizedOrderCount counts unfulfilled orders, and does not filter out
    // zero-spend customers when starting from customers.
    public static List<CustomerSpend> topCustomersBySpend(
            List<Customer> customers,
            List<Order> orders,
            int limit) {
        Map<String, List<Order>> ordersByCustomer = orders.stream()
                .collect(Collectors.groupingBy(order -> order.customer().customerId()));

        return customers.stream()
                .map(customer -> {
                    List<Order> customerOrders = ordersByCustomer.getOrDefault(
                            customer.customerId(), List.of());
                    double spend = customerOrders.stream()
                            .filter(order -> order.status().isRecognized())
                            .mapToDouble(Order::netTotal)
                            .sum();
                    return new CustomerSpend(
                            customer.customerId(),
                            customer.customerName(),
                            customerOrders.size(),
                            OrderModels.roundToTwoDecimals(spend));
                })
                .sorted(Comparator.comparingDouble(CustomerSpend::totalNetSpend)
                        .reversed()
                        .thenComparing(CustomerSpend::customerName))
                .limit(limit)
                .toList();
    }

    // Bug 3: Uses HashMap (unordered months), counts distinct line items
    // instead of summing quantities, and keeps duplicate/unsorted product names.
    public static Map<YearMonth, MonthlySummary> monthlySummaries(List<Order> orders) {
        Map<YearMonth, List<Order>> byMonth = orders.stream()
                .filter(order -> order.status().isRecognized())
                .collect(Collectors.groupingBy(
                        order -> YearMonth.from(order.orderDate()),
                        HashMap::new,
                        Collectors.toList()));

        Map<YearMonth, MonthlySummary> result = new HashMap<>();
        for (Map.Entry<YearMonth, List<Order>> entry : byMonth.entrySet()) {
            List<Order> monthOrders = entry.getValue();
            int lineItemCount = monthOrders.stream()
                    .mapToInt(order -> order.items().size())
                    .sum();
            double revenue = monthOrders.stream()
                    .mapToDouble(Order::netTotal)
                    .sum();
            List<String> productNames = monthOrders.stream()
                    .flatMap(order -> order.items().stream())
                    .map(item -> item.product().productName())
                    .toList();
            result.put(
                    entry.getKey(),
                    new MonthlySummary(
                            entry.getKey(),
                            monthOrders.size(),
                            lineItemCount,
                            OrderModels.roundToTwoDecimals(revenue),
                            productNames));
        }
        return result;
    }
}
