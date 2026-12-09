# Assignment 4 - Debugging report

## Logical defect

The original average expression was:

```java
return total / marks.size();
```

Both operands are `int`, so Java performs integer division before converting
the result to the method's `double` return type. With marks `[80, 81, 90]`,
`total` is `251` and the divisor is `3`; the faulty expression evaluates to
`83`, not `83.666666...`.

## Breakpoint and variable inspection

To reproduce the investigation in the IDE:

1. Temporarily restore the original expression above in
   `GradeCalculator.calculateAverage`.
2. Set a breakpoint on the division/return statement and launch
   `GradeReportApp` in the debugger.
3. In the Variables panel, inspect `total` (`251`), `marks` (`[80, 81, 90]`),
   and `marks.size()` (`3`). Evaluate `total / marks.size()`; the result is
   `83` because both operands are integers.
4. Change the expression to `total / (double) marks.size()` and rerun. The
   average is now `83.666666...`, formatted as `83.67`.

The final source contains the correction. The fractional-average JUnit test
guards against reintroducing the defect.

## Correction

The final implementation is:

```java
return total / (double) marks.size();
```

Casting before division makes the operation floating-point. No change to the
input values or output formatting is needed.

## Stack-trace inspection

`StackTraceDemo` deliberately calls the calculator with an empty marks list.
The captured trace in `stack-trace.txt` reports:

```text
java.lang.IllegalArgumentException: marks must not be null or empty
    at com.example.assignment4.GradeCalculator.calculateAverage(GradeCalculator.java:12)
    at com.example.assignment4.StackTraceDemo.main(StackTraceDemo.java:7)
```

- **Exception type:** `IllegalArgumentException`.
- **Likely source:** `calculateAverage` rejects an empty marks list at its input
  validation; `StackTraceDemo.main` is the caller that supplied the empty list.
- **Next debugging step:** inspect the caller's input and the validation
  condition. In a real report flow, provide marks before calling the calculator;
  for this demo, the exception is intentional and demonstrates the stack trace.
