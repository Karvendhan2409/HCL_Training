package Day14;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.ToLongFunction;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class SalesAnalyticsDemo {
    private static final int ORDER_COUNT = 1000;
    private static final List<Product> PRODUCT_CATALOG = List.of(
            new Product("Wireless Mouse", "Electronics", 24.50),
            new Product("USB-C Hub", "Electronics", 39.99),
            new Product("Headphones", "Electronics", 89.95),
            new Product("Desk Lamp", "Home", 45.00),
            new Product("Ceramic Mug", "Home", 12.25),
            new Product("Desk Mat", "Home", 21.80),
            new Product("Java Handbook", "Books", 55.00),
            new Product("Analytics Guide", "Books", 42.75),
            new Product("Coffee Beans", "Grocery", 18.50),
            new Product("Green Tea", "Grocery", 9.40));
    private static final OrderStatus[] ORDER_STATUSES = OrderStatus.values();

    public static void main(String[] args) {
        List<Order> orders = createOrders();
        Map<String, Double> revenueByCategory = revenueByCategory(orders);
        List<Map.Entry<String, Double>> topCustomers = topCustomers(orders);
        Map<OrderStatus, List<Order>> ordersByStatus = partitionByStatus(orders);
        double averageBasketSize = averageBasketSize(orders);
        String productList = commaJoinedProducts(orders.get(0));

        System.out.println("Sales analytics for " + orders.size() + " orders");
        System.out.println("\nRevenue by category (cancelled orders excluded):");
        for (Map.Entry<String, Double> categoryRevenue : revenueByCategory.entrySet()) {
            System.out.printf("- %s: $%.2f%n",
                    categoryRevenue.getKey(), categoryRevenue.getValue());
        }

        System.out.println("\nTop 3 customers by recognized revenue:");
        for (int i = 0; i < topCustomers.size(); i++) {
            Map.Entry<String, Double> customer = topCustomers.get(i);
            System.out.printf("%d. %s: $%.2f%n",
                    i + 1, customer.getKey(), customer.getValue());
        }

        System.out.println("\nOrders partitioned by status:");
        for (OrderStatus status : ORDER_STATUSES) {
            List<Order> statusOrders = ordersByStatus.getOrDefault(status, List.of());
            String sampleIds = statusOrders.stream()
                    .limit(3)
                    .map(Order::getIdLabel)
                    .collect(Collectors.joining(", "));
            System.out.printf("- %s: %d orders (sample IDs: %s)%n",
                    status, statusOrders.size(), sampleIds);
        }

        System.out.printf("%nAverage basket size: %.2f products per order%n",
                averageBasketSize);
        System.out.println("Products in order " + orders.get(0).getId()
                + ": " + productList);

        BenchmarkResult benchmark = benchmarkCpuHeavyMap(orders);
        System.out.println("\nCPU-heavy map benchmark (median of 3 runs):");
        System.out.printf("- Sequential: %.2f ms%n", benchmark.getSequentialMillis());
        System.out.printf("- Parallel:   %.2f ms%n", benchmark.getParallelMillis());
        System.out.println("- Matching checksum: " + benchmark.getChecksum());
        System.out.println("Timings vary by machine and available processor cores.");
    }

    static List<Order> createOrders() {
        List<Order> orders = new ArrayList<>(ORDER_COUNT);
        for (int orderNumber = 1; orderNumber <= ORDER_COUNT; orderNumber++) {
            int customerNumber = ((orderNumber * 37 - 1) % 100) + 1;
            String customerName = String.format("Customer-%03d", customerNumber);
            OrderStatus status = ORDER_STATUSES[(orderNumber * 7 + orderNumber / 11)
                    % ORDER_STATUSES.length];
            int basketSize = (orderNumber % 5) + 1;
            List<Product> products = new ArrayList<>(basketSize);
            for (int item = 0; item < basketSize; item++) {
                int productIndex = (orderNumber * 13 + item * 7) % PRODUCT_CATALOG.size();
                products.add(PRODUCT_CATALOG.get(productIndex));
            }
            orders.add(new Order(orderNumber, customerName, status, products));
        }
        return List.copyOf(orders);
    }

    static Map<String, Double> revenueByCategory(List<Order> orders) {
        return orders.stream()
                .filter(Order::countsTowardRevenue)
                .flatMap(Order::productStream)
                .collect(Collectors.groupingBy(
                        Product::getCategory,
                        TreeMap::new,
                        Collectors.summingDouble(Product::getPrice)));
    }

    static List<Map.Entry<String, Double>> topCustomers(List<Order> orders) {
        Map<String, Double> revenueByCustomer = orders.stream()
                .filter(Order::countsTowardRevenue)
                .collect(Collectors.groupingBy(
                        Order::getCustomerName,
                        Collectors.summingDouble(Order::getTotal)));
        List<Map.Entry<String, Double>> rankedCustomers =
                new ArrayList<>(revenueByCustomer.entrySet());
        rankedCustomers.sort(Map.Entry.<String, Double>comparingByValue(
                        Comparator.reverseOrder())
                .thenComparing(Map.Entry.comparingByKey()));
        return rankedCustomers.stream().limit(3).toList();
    }

    static Map<OrderStatus, List<Order>> partitionByStatus(List<Order> orders) {
        return orders.stream().collect(Collectors.groupingBy(Order::getStatus));
    }

    static double averageBasketSize(List<Order> orders) {
        return orders.stream()
                .mapToInt(Order::getBasketSize)
                .average()
                .getAsDouble();
    }

    static String commaJoinedProducts(Order order) {
        return order.getProducts().stream()
                .map(Product::getName)
                .collect(Collectors.joining(", "));
    }

    static long sequentialCpuHeavyMap(List<Order> orders) {
        return orders.stream().mapToLong(Order::runCpuHeavyMap).sum();
    }

    static long parallelCpuHeavyMap(List<Order> orders) {
        return orders.parallelStream().mapToLong(Order::runCpuHeavyMap).sum();
    }

    static BenchmarkResult benchmarkCpuHeavyMap(List<Order> orders) {
        long sequentialWarmup = sequentialCpuHeavyMap(orders);
        long parallelWarmup = parallelCpuHeavyMap(orders);
        if (sequentialWarmup != parallelWarmup) {
            throw new IllegalStateException("Sequential and parallel checksums differ");
        }

        List<Long> sequentialTimes = new ArrayList<>();
        List<Long> parallelTimes = new ArrayList<>();
        long checksum = sequentialWarmup;
        for (int run = 0; run < 3; run++) {
            if (run % 2 == 0) {
                checksum = measure(orders, SalesAnalyticsDemo::sequentialCpuHeavyMap,
                        sequentialTimes, checksum);
                checksum = measure(orders, SalesAnalyticsDemo::parallelCpuHeavyMap,
                        parallelTimes, checksum);
            } else {
                checksum = measure(orders, SalesAnalyticsDemo::parallelCpuHeavyMap,
                        parallelTimes, checksum);
                checksum = measure(orders, SalesAnalyticsDemo::sequentialCpuHeavyMap,
                        sequentialTimes, checksum);
            }
        }
        return new BenchmarkResult(
                checksum, median(sequentialTimes), median(parallelTimes));
    }

    private static long measure(
            List<Order> orders,
            ToLongFunction<List<Order>> operation,
            List<Long> times,
            long expectedChecksum) {
        long start = System.nanoTime();
        long result = operation.applyAsLong(orders);
        times.add(System.nanoTime() - start);
        if (result != expectedChecksum) {
            throw new IllegalStateException("CPU map result changed between runs");
        }
        return result;
    }

    private static double median(List<Long> nanosecondSamples) {
        List<Long> sortedSamples = new ArrayList<>(nanosecondSamples);
        sortedSamples.sort(Comparator.naturalOrder());
        return sortedSamples.get(sortedSamples.size() / 2) / 1_000_000.0;
    }
}

enum OrderStatus {
    PAID,
    PROCESSING,
    SHIPPED,
    CANCELLED
}

final class Product {
    private final String name;
    private final String category;
    private final double price;

    Product(String name, String category, double price) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Product name must not be blank");
        }
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("Product category must not be blank");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Product price must be finite and non-negative");
        }
        this.name = name;
        this.category = category;
        this.price = price;
    }

    String getName() {
        return name;
    }

    String getCategory() {
        return category;
    }

    double getPrice() {
        return price;
    }
}

final class Order {
    private static final int CPU_WORK_ITERATIONS = 4000;

    private final int id;
    private final String customerName;
    private final OrderStatus status;
    private final List<Product> products;

    Order(int id, String customerName, OrderStatus status, List<Product> products) {
        if (id <= 0) {
            throw new IllegalArgumentException("Order ID must be positive");
        }
        if (customerName == null || customerName.isBlank()) {
            throw new IllegalArgumentException("Customer name must not be blank");
        }
        if (status == null) {
            throw new IllegalArgumentException("Order status must not be null");
        }
        if (products == null || products.isEmpty()) {
            throw new IllegalArgumentException("An order must contain at least one product");
        }
        this.id = id;
        this.customerName = customerName;
        this.status = status;
        this.products = List.copyOf(products);
    }

    int getId() {
        return id;
    }

    String getIdLabel() {
        return Integer.toString(id);
    }

    String getCustomerName() {
        return customerName;
    }

    OrderStatus getStatus() {
        return status;
    }

    List<Product> getProducts() {
        return products;
    }

    Stream<Product> productStream() {
        return products.stream();
    }

    int getBasketSize() {
        return products.size();
    }

    double getTotal() {
        return products.stream().mapToDouble(Product::getPrice).sum();
    }

    boolean countsTowardRevenue() {
        return status != OrderStatus.CANCELLED;
    }

    long runCpuHeavyMap() {
        long value = id * 0x9E3779B97F4A7C15L + products.size();
        for (int iteration = 0; iteration < CPU_WORK_ITERATIONS; iteration++) {
            value ^= value << 13;
            value ^= value >>> 7;
            value ^= value << 17;
            value += iteration + products.size();
        }
        return value;
    }
}

final class BenchmarkResult {
    private final long checksum;
    private final double sequentialMillis;
    private final double parallelMillis;

    BenchmarkResult(long checksum, double sequentialMillis, double parallelMillis) {
        this.checksum = checksum;
        this.sequentialMillis = sequentialMillis;
        this.parallelMillis = parallelMillis;
    }

    long getChecksum() {
        return checksum;
    }

    double getSequentialMillis() {
        return sequentialMillis;
    }

    double getParallelMillis() {
        return parallelMillis;
    }
}
