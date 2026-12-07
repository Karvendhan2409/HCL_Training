# Day 16 - Price Aggregator

This demo compares fetching a product price from three simulated slow suppliers
using sequential calls, `ExecutorService` with `Callable`, and
`CompletableFuture.allOf`. Supplier delays are 1, 1.5, and 2 seconds, so the
sequential run takes roughly 4.5 seconds while concurrent runs take roughly
2 seconds. Actual timings depend on the machine.

The final example makes Supplier B fail. Its `CompletableFuture.exceptionally`
handler reports the failure and returns an unavailable quote without discarding
the other suppliers' successful quotes.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day16/*.java
java -cp out Day16.PriceAggregatorDemo
```

## Verify

```powershell
javac -d out DAILY_TASK/Day16/*.java
java -cp out Day16.PriceAggregatorDemoTest
```
