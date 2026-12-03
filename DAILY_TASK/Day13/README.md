# Day 13 - Product Filter Engine

This plain Java demo filters an in-memory product catalog by a composed
`Predicate`: maximum price, category, and in-stock status. It then transforms
matching products through `Function.andThen` chains, prints them with a
`Consumer`, and creates a default product with a `Supplier`.

The functional callbacks use method references wherever a method reference can
express the behavior, including the price and category checks through bound
predicate methods. No inline lambdas are needed.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day13/*.java
java -cp out Day13.ProductFilterEngine
```

## Verify

```powershell
javac -d out DAILY_TASK/Day13/*.java
java -cp out Day13.ProductFilterEngineTest
```

The verification checks that all three filters are applied and that the
transformation chains and default-product factory return the expected values.
