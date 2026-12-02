package Day9;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GenericToolkitDemo {
    public static void main(String[] args) throws IOException {
        demonstrateGenerics();
        demonstrateWildcardMethods();
        readProducts(resolveProductsPath(args));
        demonstrateCloseOrder();
    }

    private static void demonstrateGenerics() {
        Pair<String, Integer> course = new Pair<>("Java Generics", 9);
        System.out.println("Pair: " + course.getFirst() + " | " + course.getSecond());

        Box<Double> priceBox = new Box<>(19.99);
        System.out.println("Box value: " + priceBox.getValue());

        System.out.println("Max integer: " + GenericToolkit.max(17, 42));
        System.out.println("Max word: " + GenericToolkit.max("pear", "apple"));
    }

    private static void demonstrateWildcardMethods() {
        List<String> names = Arrays.asList("Asha", "Ben", "Chen");
        GenericToolkit.printItems(names);

        List<Double> prices = Arrays.asList(12.50, 8.25, 4.00);
        System.out.println("Price total: " + GenericToolkit.sumNumbers(prices));

        List<Number> numbers = new ArrayList<>();
        GenericToolkit.addIntegers(numbers, Arrays.asList(3, 5, 8));
        System.out.println("Numbers after adding integers: " + numbers);
    }

    private static Path resolveProductsPath(String[] args) {
        if (args.length > 0) {
            return Path.of(args[0]);
        }

        Path fromRepositoryRoot = Path.of("DAILY_TASK", "Day9", "products.csv");
        if (Files.exists(fromRepositoryRoot)) {
            return fromRepositoryRoot;
        }
        return Path.of("products.csv");
    }

    private static void readProducts(Path path) throws IOException {
        System.out.println("\nProducts from " + path + ":");
        try (BufferedReader reader = Files.newBufferedReader(path)) {
            String header = reader.readLine();
            if (header == null || !header.equals("id,name,price")) {
                throw new IOException("Expected CSV header: id,name,price");
            }

            String line;
            int lineNumber = 1;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] columns = line.split(",", -1);
                if (columns.length != 3 || columns[0].isBlank()
                        || columns[1].isBlank()) {
                    throw new IOException("Invalid product row at line " + lineNumber);
                }

                try {
                    int id = Integer.parseInt(columns[0].trim());
                    double price = Double.parseDouble(columns[2].trim());
                    System.out.printf("- %d | %s | $%.2f%n",
                            id, columns[1].trim(), price);
                } catch (NumberFormatException exception) {
                    throw new IOException("Invalid number at CSV line " + lineNumber,
                            exception);
                }
            }
        }
    }

    private static void demonstrateCloseOrder() {
        System.out.println("\nClosing AutoCloseable resources:");
        try (NamedResource outer = new NamedResource("outer");
             NamedResource inner = new NamedResource("inner")) {
            System.out.println("Resources opened: outer, then inner");
        }
    }
}

class Pair<K, V> {
    private final K first;
    private final V second;

    Pair(K first, V second) {
        this.first = first;
        this.second = second;
    }

    K getFirst() {
        return first;
    }

    V getSecond() {
        return second;
    }
}

class Box<T extends Number> {
    private final T value;

    Box(T value) {
        this.value = value;
    }

    T getValue() {
        return value;
    }
}

class GenericToolkit {
    static <T extends Comparable<T>> T max(T first, T second) {
        return first.compareTo(second) >= 0 ? first : second;
    }

    static void printItems(List<?> items) {
        System.out.println("Items: " + items);
    }

    static double sumNumbers(List<? extends Number> numbers) {
        double total = 0;
        for (Number number : numbers) {
            total += number.doubleValue();
        }
        return total;
    }

    static void addIntegers(List<? super Integer> destination,
                            List<Integer> values) {
        destination.addAll(values);
    }
}

class NamedResource implements AutoCloseable {
    private final String name;

    NamedResource(String name) {
        this.name = name;
        System.out.println("Opened " + name);
    }

    @Override
    public void close() {
        System.out.println("Closed " + name);
    }
}
