package Day16;

import java.util.List;

public class PriceAggregatorDemoTest {
    public static void main(String[] args) throws Exception {
        List<PriceSupplier> suppliers = List.of(
                new SimulatedPriceSupplier("Supplier A", 0, 10.00),
                new SimulatedPriceSupplier("Supplier B", 0, 8.50),
                new SimulatedPriceSupplier("Supplier C", 0, 12.25));

        verifySequentialResults(suppliers);
        verifyExecutorResults(suppliers);
        verifyCompletableFutureResults(suppliers);
        verifyCompletableFutureFailureFallback();
        System.out.println("Price aggregator checks passed.");
    }

    private static void verifySequentialResults(List<PriceSupplier> suppliers)
            throws InterruptedException {
        List<PriceQuote> quotes =
                PriceAggregatorDemo.fetchSequentially(suppliers, "TEST-1");
        check(quotes.size() == 3 && quotes.get(1).price() == 8.50,
                "Sequential fetching should return all supplier prices in input order");
    }

    private static void verifyExecutorResults(List<PriceSupplier> suppliers) throws Exception {
        List<PriceQuote> quotes = PriceAggregatorDemo.fetchWithExecutor(suppliers, "TEST-1");
        check(quotes.size() == 3 && quotes.get(2).price() == 12.25,
                "ExecutorService fetching should return all supplier prices");
    }

    private static void verifyCompletableFutureResults(List<PriceSupplier> suppliers) {
        List<PriceQuote> quotes =
                PriceAggregatorDemo.fetchWithCompletableFutures(suppliers, "TEST-1");
        check(quotes.size() == 3 && quotes.get(0).price() == 10.00,
                "CompletableFuture.allOf should wait for and return all supplier prices");
    }

    private static void verifyCompletableFutureFailureFallback() {
        List<PriceSupplier> suppliers = List.of(
                new SimulatedPriceSupplier("Supplier A", 0, 10.00),
                new SimulatedPriceSupplier("Supplier B", 0, 8.50, true),
                new SimulatedPriceSupplier("Supplier C", 0, 12.25));
        List<PriceQuote> quotes =
                PriceAggregatorDemo.fetchWithCompletableFuturesHandlingFailure(
                        suppliers, "TEST-1");

        check(quotes.size() == 3 && !quotes.get(1).available(),
                "A failed supplier should resolve to an unavailable quote");
        check(quotes.get(0).available() && quotes.get(2).available(),
                "A supplier failure should not discard successful quotes");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
