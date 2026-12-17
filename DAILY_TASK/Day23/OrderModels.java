package Day23;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public final class OrderModels {
    private OrderModels() {
    }

    public enum CustomerTier {
        BRONZE,
        SILVER,
        GOLD
    }

    public enum OrderStatus {
        DELIVERED,
        SHIPPED,
        CANCELLED,
        RETURNED;

        public boolean isRecognized() {
            return this == DELIVERED || this == SHIPPED;
        }
    }

    public record Customer(
            String customerId,
            String customerName,
            String city,
            CustomerTier tier) {
    }

    public record Product(
            String productId,
            String productName,
            String category,
            double unitPrice) {
    }

    public record OrderItem(
            Product product,
            int quantity,
            double unitPrice) {
        public double grossTotal() {
            return quantity * unitPrice;
        }
    }

    public record Order(
            String orderId,
            Customer customer,
            LocalDate orderDate,
            OrderStatus status,
            int discountPercent,
            List<OrderItem> items) {
        public Order {
            if (discountPercent < 0 || discountPercent > 100) {
                throw new IllegalArgumentException(
                        "Discount percent must be between 0 and 100");
            }
            items = List.copyOf(items);
        }

        public double discountFactor() {
            return (100.0 - discountPercent) / 100.0;
        }

        public double netTotal() {
            double gross = items.stream()
                    .mapToDouble(OrderItem::grossTotal)
                    .sum();
            return roundToTwoDecimals(gross * discountFactor());
        }
    }

    public record CustomerSpend(
            String customerId,
            String customerName,
            long recognizedOrderCount,
            double totalNetSpend) {
    }

    public record MonthlySummary(
            YearMonth month,
            long orderCount,
            int totalUnits,
            double netRevenue,
            List<String> distinctProductsSorted) {
        public MonthlySummary {
            distinctProductsSorted = List.copyOf(distinctProductsSorted);
        }
    }

    public static double roundToTwoDecimals(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
