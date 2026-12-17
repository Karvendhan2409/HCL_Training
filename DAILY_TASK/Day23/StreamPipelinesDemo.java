package Day23;

import Day23.OrderModels.Customer;
import Day23.OrderModels.Order;
import java.util.List;

public final class StreamPipelinesDemo {
    private StreamPipelinesDemo() {
    }

    public static void main(String[] args) {
        List<Customer> customers = OrderDataset.customers();
        List<Order> orders = OrderDataset.orders();

        System.out.println("=== Pipeline 1: Net Revenue by Category ===");
        System.out.println("Initial (buggy):   "
                + InitialCopilotStreamPipelines.netRevenueByCategory(orders));
        System.out.println("Corrected:         "
                + StreamPipelines.netRevenueByCategory(orders));

        System.out.println("\n=== Pipeline 2: Top 3 Customers by Recognized Spend ===");
        System.out.println("Initial (buggy):   "
                + InitialCopilotStreamPipelines.topCustomersBySpend(customers, orders, 3));
        System.out.println("Corrected:         "
                + StreamPipelines.topCustomersBySpend(customers, orders, 3));

        System.out.println("\n=== Pipeline 3: Monthly Summaries ===");
        System.out.println("Initial (buggy):   "
                + InitialCopilotStreamPipelines.monthlySummaries(orders));
        System.out.println("Corrected:         "
                + StreamPipelines.monthlySummaries(orders));
    }
}
