# Day 9 - Generic Toolkit

This demo covers generic classes and methods, bounded type parameters, wildcard
variance, CSV file reading, and try-with-resources cleanup order.

## Run

From the project root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day9/GenericToolkitDemo.java
java -cp out Day9.GenericToolkitDemo
```

The demo finds `products.csv` when run from the project root or from this folder.
To provide a different CSV file, pass its path as the first argument:

```powershell
java -cp out Day9.GenericToolkitDemo DAILY_TASK/Day9/products.csv
```

## Concepts

| Concept | Purpose |
| --- | --- |
| `Pair<K, V>` | Stores two values with independently chosen types. |
| `Box<T extends Number>` | Restricts the boxed type to `Number` subclasses. |
| `<T extends Comparable<T>> max()` | Returns the greater of two comparable values. |
| `List<?>` | Reads and prints a list without depending on its element type. |
| `List<? extends Number>` | Reads numeric values to calculate their total. |
| `List<? super Integer>` | Accepts integers into a list of integers or a supertype. |
| Try-with-resources | Reads product rows and closes the reader automatically. |
| `AutoCloseable` | Shows that nested resources close in reverse declaration order. |
