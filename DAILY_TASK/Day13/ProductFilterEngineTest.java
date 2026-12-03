package Day13;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;

public class ProductFilterEngineTest {
    public static void main(String[] args) {
        ProductFilters filters = new ProductFilters(
                new BigDecimal("50.00"), "electronics");
        List<Product> products = List.of(
                new Product(1, "Mouse", "Electronics", "25.00", 3),
                new Product(5, "At limit", "Electronics", "50.00", 1),
                new Product(2, "Expensive", "Electronics", "75.00", 2),
                new Product(3, "Out of stock", "Electronics", "10.00", 0),
                new Product(4, "Wrong category", "Home", "10.00", 1));

        List<Product> matches = products.stream()
                .filter(filters.asPredicate())
                .toList();
        check(matches.size() == 2
                        && matches.get(0).getId() == 1
                        && matches.get(1).getId() == 5,
                "Composed filters must enforce price, category, and stock");

        ProductTransformations transformations =
                new ProductTransformations(new DiscountPolicy(new BigDecimal("0.10")));
        check("MOUSE".equals(transformations.getDisplayName(matches.get(0))),
                "Name transformation should normalize the product name");
        check(transformations.getDiscountedPrice(matches.get(0))
                        .compareTo(new BigDecimal("22.50")) == 0,
                "Discount transformation should calculate the expected price");
        Supplier<Product> defaultProductSupplier = Product::createDefault;
        check("USB-C Cable".equals(defaultProductSupplier.get().getName()),
                "Supplier should create a default product");

        System.out.println("Product filter engine checks passed.");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
