# Day 16 - Price Aggregator

This demo compares fetching a product price from three simulated slow suppliers
using sequential calls, `ExecutorService` with `Callable`, and
`CompletableFuture.allOf`. Supplier delays are 1, 1.5, and 2 seconds, so the
sequential run takes roughly 4.5 seconds while concurrent runs take roughly
2 seconds. Actual timings depend on the machine.

The final example makes Supplier B fail. Its `CompletableFuture.exceptionally`
handler reports the failure and returns an unavailable quote without discarding
the other suppliers' successful quotes.

## Shape and Invoice Lab (Java 21+)

`ShapeInvoiceLab` models `Circle`, `Rectangle`, and `Triangle` as records behind
a sealed `Shape` interface. Its pattern-matching switch is exhaustive over the
permitted shape types. The lab also builds an invoice email with a text block,
cleans input with `strip()` and `isBlank()`, and catches the
`UnsupportedOperationException` from modifying a `List.of(...)` list.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day16/*.java
java -cp out Day16.PriceAggregatorDemo
java -cp out Day16.ShapeInvoiceLab
```

## Verify

```powershell
javac -d out DAILY_TASK/Day16/*.java
java -cp out Day16.PriceAggregatorDemoTest
java -cp out Day16.ShapeInvoiceLabTest
```
