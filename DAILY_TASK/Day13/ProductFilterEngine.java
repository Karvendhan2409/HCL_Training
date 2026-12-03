package Day13;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.function.Supplier;

public class ProductFilterEngine {
    public static void main(String[] args) {
        List<Product> products = new ArrayList<>(List.of(
                new Product(101, "Wireless Mouse", "Electronics", "24.99", 12),
                new Product(102, "Desk Lamp", "Home", "38.50", 8),
                new Product(103, "USB-C Hub", "Electronics", "79.95", 4),
                new Product(104, "Bluetooth Speaker", "Electronics", "129.00", 6),
                new Product(105, "Webcam", "Electronics", "59.99", 0),
                new Product(106, "Notebook Set", "Stationery", "12.00", 25)));

        Supplier<Product> defaultProductSupplier = Product::createDefault;
        Product defaultProduct = defaultProductSupplier.get();
        products.add(defaultProduct);
        System.out.println("Supplier added default product: " + defaultProduct.getName());

        ProductFilters filters = new ProductFilters(
                new BigDecimal("100.00"), "Electronics");
        Predicate<Product> composedPredicate = filters.asPredicate();

        ProductTransformations transformations =
                new ProductTransformations(new DiscountPolicy(new BigDecimal("0.10")));
        Consumer<Product> productPrinter = new ProductPrinter(transformations)::print;

        System.out.println("\nMatching products (Electronics, up to $100, in stock):");
        products.stream()
                .filter(composedPredicate)
                .forEach(productPrinter);
    }
}

final class Product {
    private final int id;
    private final String name;
    private final String category;
    private final BigDecimal price;
    private final int stock;

    Product(int id, String name, String category, String price, int stock) {
        if (id <= 0) {
            throw new IllegalArgumentException("Product ID must be positive");
        }
        if (stock < 0) {
            throw new IllegalArgumentException("Stock must not be negative");
        }
        this.id = id;
        this.name = requireText(name, "Product name");
        this.category = requireText(category, "Product category");
        this.price = new BigDecimal(price);
        if (this.price.signum() < 0) {
            throw new IllegalArgumentException("Price must not be negative");
        }
        this.stock = stock;
    }

    static Product createDefault() {
        return new Product(107, "USB-C Cable", "Electronics", "9.99", 20);
    }

    int getId() {
        return id;
    }

    String getName() {
        return name;
    }

    String getCategory() {
        return category;
    }

    BigDecimal getPrice() {
        return price;
    }

    boolean isInStock() {
        return stock > 0;
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value.trim();
    }

    @Override
    public String toString() {
        return String.format(
                "%d | %s | %s | $%s | stock: %d",
                id, name, category, price.toPlainString(), stock);
    }
}

final class ProductFilters {
    private final BigDecimal maximumPrice;
    private final String category;

    ProductFilters(BigDecimal maximumPrice, String category) {
        if (maximumPrice == null || maximumPrice.signum() < 0) {
            throw new IllegalArgumentException("Maximum price must not be negative");
        }
        this.maximumPrice = maximumPrice;
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category must not be blank");
        }
        this.category = category.trim();
    }

    Predicate<Product> asPredicate() {
        Predicate<Product> pricePredicate = this::isWithinPrice;
        return pricePredicate
                .and(this::isInCategory)
                .and(Product::isInStock);
    }

    private boolean isWithinPrice(Product product) {
        return product.getPrice().compareTo(maximumPrice) <= 0;
    }

    private boolean isInCategory(Product product) {
        return category.equalsIgnoreCase(product.getCategory());
    }
}

final class ProductTransformations {
    private final Function<Product, String> displayName;
    private final Function<Product, BigDecimal> discountedPrice;

    ProductTransformations(DiscountPolicy discountPolicy) {
        NameNormalizer nameNormalizer = new NameNormalizer();
        this.displayName = ((Function<Product, String>) Product::getName)
                .andThen(nameNormalizer::normalize);
        this.discountedPrice = ((Function<Product, BigDecimal>) Product::getPrice)
                .andThen(discountPolicy::apply);
    }

    String getDisplayName(Product product) {
        return displayName.apply(product);
    }

    BigDecimal getDiscountedPrice(Product product) {
        return discountedPrice.apply(product);
    }
}

final class NameNormalizer {
    String normalize(String name) {
        return name.toUpperCase(Locale.ROOT);
    }
}

final class DiscountPolicy {
    private final BigDecimal discountRate;

    DiscountPolicy(BigDecimal discountRate) {
        if (discountRate == null
                || discountRate.signum() < 0
                || discountRate.compareTo(BigDecimal.ONE) > 0) {
            throw new IllegalArgumentException("Discount rate must be between 0 and 1");
        }
        this.discountRate = discountRate;
    }

    BigDecimal apply(BigDecimal price) {
        return price.multiply(BigDecimal.ONE.subtract(discountRate))
                .setScale(2, RoundingMode.HALF_UP);
    }
}

final class ProductPrinter {
    private final ProductTransformations transformations;

    ProductPrinter(ProductTransformations transformations) {
        this.transformations = transformations;
    }

    void print(Product product) {
        System.out.printf(
                "%d | %s | %s | price: $%s | after discount: $%s%n",
                product.getId(),
                transformations.getDisplayName(product),
                product.getCategory(),
                product.getPrice().setScale(2, RoundingMode.HALF_UP).toPlainString(),
                transformations.getDiscountedPrice(product).toPlainString());
    }
}
