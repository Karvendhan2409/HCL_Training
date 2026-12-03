# Day 14 - Sales Analytics

This plain Java demo generates 1,000 deterministic orders and uses streams and
collectors to report:

- Revenue by product category with `groupingBy` and `summingDouble`.
- The top three customers by recognized revenue.
- Orders grouped by status, average basket size, and a comma-joined product list.
- Sequential and parallel timings for a CPU-heavy per-order map.

Cancelled orders are excluded from revenue and customer rankings, but are still
included in status counts and basket-size calculations. The benchmark warms up
both paths, takes the median of three alternating runs, and checks that both
paths produce the same checksum. Timings depend on the machine and available
processor cores.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day14/*.java
java -cp out Day14.SalesAnalyticsDemo
```

## Verify

```powershell
javac -d out DAILY_TASK/Day14/*.java
java -cp out Day14.SalesAnalyticsDemoTest
```
