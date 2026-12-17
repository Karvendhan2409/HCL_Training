package Day23;

import Day23.OrderModels.Customer;
import Day23.OrderModels.CustomerTier;
import Day23.OrderModels.Order;
import Day23.OrderModels.OrderItem;
import Day23.OrderModels.OrderStatus;
import Day23.OrderModels.Product;
import java.time.LocalDate;
import java.util.List;

public final class OrderDataset {
    private OrderDataset() {
    }

    public static List<Customer> customers() {
        return List.of(
                new Customer("C1", "Asha Nair", "Bengaluru", CustomerTier.GOLD),
                new Customer("C2", "Ravi Kumar", "Chennai", CustomerTier.SILVER),
                new Customer("C3", "Meera Shah", "Mumbai", CustomerTier.GOLD),
                new Customer("C4", "Nitin Rao", "Hyderabad", CustomerTier.BRONZE),
                new Customer("C5", "Leena Das", "Pune", CustomerTier.SILVER));
    }

    public static List<Product> products() {
        return List.of(
                new Product("P1", "Laptop Stand", "Electronics", 1500.00),
                new Product("P2", "Mechanical Keyboard", "Electronics", 4000.00),
                new Product("P3", "Clean Code Book", "Books", 800.00),
                new Product("P4", "Desk Lamp", "Home", 1200.00),
                new Product("P5", "Ergonomic Chair", "Furniture", 9500.00));
    }

    public static List<Order> orders() {
        List<Customer> customers = customers();
        List<Product> products = products();

        Customer c1 = customers.get(0);
        Customer c2 = customers.get(1);
        Customer c3 = customers.get(2);
        Customer c4 = customers.get(3);

        Product p1 = products.get(0);
        Product p2 = products.get(1);
        Product p3 = products.get(2);
        Product p4 = products.get(3);

        return List.of(
                new Order(
                        "O101",
                        c1,
                        LocalDate.of(2026, 10, 5),
                        OrderStatus.DELIVERED,
                        10,
                        List.of(
                                new OrderItem(p1, 2, 1500.00),
                                new OrderItem(p3, 1, 800.00))),
                new Order(
                        "O102",
                        c1,
                        LocalDate.of(2026, 10, 12),
                        OrderStatus.SHIPPED,
                        0,
                        List.of(new OrderItem(p2, 1, 4000.00))),
                new Order(
                        "O103",
                        c2,
                        LocalDate.of(2026, 10, 18),
                        OrderStatus.CANCELLED,
                        0,
                        List.of(new OrderItem(p2, 2, 4000.00))),
                new Order(
                        "O104",
                        c2,
                        LocalDate.of(2026, 11, 2),
                        OrderStatus.DELIVERED,
                        25,
                        List.of(new OrderItem(p4, 2, 1200.00))),
                new Order(
                        "O105",
                        c3,
                        LocalDate.of(2026, 11, 10),
                        OrderStatus.DELIVERED,
                        0,
                        List.of(
                                new OrderItem(p1, 1, 1500.00),
                                new OrderItem(p4, 1, 1200.00))),
                new Order(
                        "O106",
                        c3,
                        LocalDate.of(2026, 11, 20),
                        OrderStatus.RETURNED,
                        0,
                        List.of(new OrderItem(p3, 3, 800.00))),
                new Order(
                        "O107",
                        c4,
                        LocalDate.of(2026, 11, 25),
                        OrderStatus.DELIVERED,
                        0,
                        List.of(new OrderItem(p3, 2, 800.00))));
    }
}
