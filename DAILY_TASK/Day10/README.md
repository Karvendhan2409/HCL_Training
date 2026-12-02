# Day 10 - JVM Memory Lab

This lab compares stack limits, heap limits, string-building performance,
garbage-collection logging, and boxed integer identity. The program runs the
stack, heap, and GC probes in separate JVM processes so their JVM options do not
affect the main demo. The heap probe is capped at 64 MiB.

## Run

From the project root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day10/MemoryLabDemo.java
java -cp out Day10.MemoryLabDemo
```

The program prints the observed results in a Markdown table. Stack depth,
timings, and GC log counts depend on the JVM and machine.

## Experiments

| Experiment | What to notice |
| --- | --- |
| `-Xss256k` vs. `-Xss1m` | The smaller thread stack usually overflows at a shallower recursive depth. |
| `-Xmx64m` | Retained 1 MiB arrays eventually trigger `OutOfMemoryError`; the process catches it and reports how many blocks it retained. |
| String `+=` vs. `StringBuilder` | Repeated immutable-string concatenation typically takes longer as it creates intermediate strings. Times are reported in microseconds as the median of three runs. |
| `-Xlog:gc` | The GC probe allocates then releases memory and requests an explicit collection; GC log lines are counted in the table. |
| `Integer.valueOf` and `==` | The cached `127` references compare identical; `==` checks identity, while `equals()` checks numeric value. Do not rely on identity for values outside the guaranteed cache range. |

The recursion, allocation loop, and GC request are deliberate demonstrations.
All memory-intensive probes run in child JVMs with bounded stack or heap settings.
