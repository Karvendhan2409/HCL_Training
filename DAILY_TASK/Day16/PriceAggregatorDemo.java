package Day16;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class PriceAggregatorDemo {
    private static final String PRODUCT_CODE = "LAPTOP-100";

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        List<PriceSupplier> suppliers = List.of(
                new SimulatedPriceSupplier("Supplier A", 1_000, 1_099.99),
                new SimulatedPriceSupplier("Supplier B", 1_500, 1_049.50),
                new SimulatedPriceSupplier("Supplier C", 2_000, 1_124.75));

        System.out.println("Price comparison for " + PRODUCT_CODE);
        long start = System.nanoTime();
        List<PriceQuote> sequentialQuotes = fetchSequentially(suppliers, PRODUCT_CODE);
        printResults("Sequential", sequentialQuotes, start);

        start = System.nanoTime();
        List<PriceQuote> executorQuotes = fetchWithExecutor(suppliers, PRODUCT_CODE);
        printResults("ExecutorService + Callable", executorQuotes, start);

        start = System.nanoTime();
        List<PriceQuote> futureQuotes = fetchWithCompletableFutures(suppliers, PRODUCT_CODE);
        printResults("CompletableFuture.allOf", futureQuotes, start);

        List<PriceSupplier> unreliableSuppliers = List.of(
                suppliers.get(0),
                new SimulatedPriceSupplier("Supplier B", 1_500, 1_049.50, true),
                suppliers.get(2));
        System.out.println("\nCompletableFuture failure handling:");
        List<PriceQuote> resilientQuotes =
                fetchWithCompletableFuturesHandlingFailure(unreliableSuppliers, PRODUCT_CODE);
        printQuotes(resilientQuotes);
    }

    static List<PriceQuote> fetchSequentially(
            List<PriceSupplier> suppliers, String productCode) throws InterruptedException {
        List<PriceQuote> quotes = new ArrayList<>();
        for (PriceSupplier supplier : suppliers) {
            quotes.add(supplier.fetchPrice(productCode));
        }
        return List.copyOf(quotes);
    }

    static List<PriceQuote> fetchWithExecutor(
            List<PriceSupplier> suppliers, String productCode)
            throws InterruptedException, ExecutionException {
        ExecutorService executor = Executors.newFixedThreadPool(suppliers.size());
        try {
            List<Callable<PriceQuote>> tasks = suppliers.stream()
                    .<Callable<PriceQuote>>map(supplier -> () -> supplier.fetchPrice(productCode))
                    .toList();
            List<Future<PriceQuote>> futures = executor.invokeAll(tasks);
            List<PriceQuote> quotes = new ArrayList<>(futures.size());
            for (Future<PriceQuote> future : futures) {
                quotes.add(future.get());
            }
            return List.copyOf(quotes);
        } finally {
            executor.shutdownNow();
        }
    }

    static List<PriceQuote> fetchWithCompletableFutures(
            List<PriceSupplier> suppliers, String productCode) {
        ExecutorService executor = Executors.newFixedThreadPool(suppliers.size());
        try {
            List<CompletableFuture<PriceQuote>> futures = suppliers.stream()
                    .map(supplier -> CompletableFuture.supplyAsync(
                            () -> fetchUnchecked(supplier, productCode), executor))
                    .toList();
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
            return futures.stream().map(CompletableFuture::join).toList();
        } finally {
            executor.shutdownNow();
        }
    }

    static List<PriceQuote> fetchWithCompletableFuturesHandlingFailure(
            List<PriceSupplier> suppliers, String productCode) {
        ExecutorService executor = Executors.newFixedThreadPool(suppliers.size());
        try {
            List<CompletableFuture<PriceQuote>> futures = suppliers.stream()
                    .map(supplier -> CompletableFuture
                            .supplyAsync(() -> fetchUnchecked(supplier, productCode), executor)
                            .exceptionally(error -> {
                                System.out.println(supplier.name() + " failed: "
                                        + rootCauseMessage(error) + "; using unavailable quote.");
                                return PriceQuote.unavailable(supplier.name(), productCode);
                            }))
                    .toList();
            CompletableFuture.allOf(futures.toArray(CompletableFuture[]::new)).join();
            return futures.stream().map(CompletableFuture::join).toList();
        } finally {
            executor.shutdownNow();
        }
    }

    private static PriceQuote fetchUnchecked(PriceSupplier supplier, String productCode) {
        try {
            return supplier.fetchPrice(productCode);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while fetching from " + supplier.name(),
                    exception);
        }
    }

    private static String rootCauseMessage(Throwable error) {
        Throwable cause = error;
        while (cause.getCause() != null) {
            cause = cause.getCause();
        }
        return cause.getMessage();
    }

    private static void printResults(String method, List<PriceQuote> quotes, long startNanos) {
        System.out.printf("%n%s (%.2f s):%n",
                method, (System.nanoTime() - startNanos) / 1_000_000_000.0);
        printQuotes(quotes);
    }

    private static void printQuotes(List<PriceQuote> quotes) {
        for (PriceQuote quote : quotes) {
            if (quote.available()) {
                System.out.printf("- %s: $%.2f%n", quote.supplierName(), quote.price());
            } else {
                System.out.printf("- %s: unavailable%n", quote.supplierName());
            }
        }
    }
}

interface PriceSupplier {
    String name();

    PriceQuote fetchPrice(String productCode) throws InterruptedException;
}

final class SimulatedPriceSupplier implements PriceSupplier {
    private final String name;
    private final long delayMillis;
    private final double price;
    private final boolean fails;

    SimulatedPriceSupplier(String name, long delayMillis, double price) {
        this(name, delayMillis, price, false);
    }

    SimulatedPriceSupplier(String name, long delayMillis, double price, boolean fails) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Supplier name must not be blank");
        }
        if (delayMillis < 0) {
            throw new IllegalArgumentException("Delay must not be negative");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be finite and non-negative");
        }
        this.name = name;
        this.delayMillis = delayMillis;
        this.price = price;
        this.fails = fails;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public PriceQuote fetchPrice(String productCode) throws InterruptedException {
        Thread.sleep(delayMillis);
        if (fails) {
            throw new IllegalStateException(name + " is temporarily unavailable");
        }
        return new PriceQuote(name, productCode, price, true);
    }
}

record PriceQuote(String supplierName, String productCode, double price, boolean available) {
    PriceQuote {
        if (supplierName == null || supplierName.isBlank()) {
            throw new IllegalArgumentException("Supplier name must not be blank");
        }
        if (productCode == null || productCode.isBlank()) {
            throw new IllegalArgumentException("Product code must not be blank");
        }
        if (!Double.isFinite(price) || price < 0) {
            throw new IllegalArgumentException("Price must be finite and non-negative");
        }
    }

    static PriceQuote unavailable(String supplierName, String productCode) {
        return new PriceQuote(supplierName, productCode, 0, false);
    }
}
