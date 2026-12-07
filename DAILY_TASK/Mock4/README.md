# Mock 4 - Collections Framework

This library-catalog demo covers `List`, `Set`, `Map`, and `Queue`, plus
`Comparable`, `Comparator`, and common iteration patterns.

## What it demonstrates

- `ArrayList<Book>` holds the catalog in insertion order. `Book` implements
  `Comparable<Book>` for natural title order; a `Comparator` orders by author.
- `HashSet<String>` stores unique genres.
- `HashMap` provides ISBN lookup and genre counts when key order is not needed.
  `TreeMap` counts the same genres in sorted-key order.
- `ArrayDeque` implements a FIFO hold-request queue.
- Iteration examples include enhanced `for`, `forEach`, `Map.entrySet()`,
  `Iterator.remove()`, and repeated `Queue.poll()`.

## Choosing collections

- Choose `ArrayList` for this catalog: it offers fast indexed reads and
  efficient iteration, and appending is usually inexpensive. `LinkedList` has
  slow indexed access and per-node memory overhead; it can suit frequent
  insertion/removal at the ends or through an existing iterator. For a typical
  queue, `ArrayDeque` is usually a better choice than `LinkedList`.
- Choose `HashMap` for average constant-time key lookup when iteration order
  does not matter. Choose `TreeMap` when keys must stay sorted, accepting
  logarithmic lookup and insertion.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Mock4/*.java
java -cp out Mock4.CollectionsFrameworkDemo
```

## Verify

```powershell
javac -d out DAILY_TASK/Mock4/*.java
java -cp out Mock4.CollectionsFrameworkDemoTest
```
