# Day 17 - Shape and Invoice Lab

This Java 21+ demo models `Circle`, `Rectangle`, and `Triangle` as records behind
a sealed `Shape` interface. An exhaustive pattern-matching switch calculates
each area.

It also builds an invoice email using a text block, cleans user input with
`strip()` and `isBlank()`, and demonstrates the
`UnsupportedOperationException` thrown when modifying a `List.of(...)` list.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day17/*.java
java -cp out Day17.ShapeInvoiceLab
```

## Verify

```powershell
javac -d out DAILY_TASK/Day17/*.java
java -cp out Day17.ShapeInvoiceLabTest
```
