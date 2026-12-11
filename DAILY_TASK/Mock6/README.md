# Mock 6 - Student Performance Analytics and Management System

This Java 21 application manages 12 student records and produces functional
analytics with immutable collections.

## Features

- A validated, immutable `Student` record with three subject marks
- `Predicate` and Streams filtering for percentages above 75%
- `mapToDouble()` and `average()` for overall mark analytics
- Highest-total lookup with `Optional`
- Department grouping with `Collectors.groupingBy()`
- Descending total-mark sorting with `Comparator`
- Department statistics and topper lists
- Asynchronous report generation with `CompletableFuture`
- Method references and lambda expressions throughout

## Run

From the repository root:

```powershell
javac -d out DAILY_TASK/Mock6/*.java
java -cp out Mock6.StudentPerformanceDemo
```

## Verify

```powershell
javac -d out DAILY_TASK/Mock6/*.java
java -cp out Mock6.StudentPerformanceDemoTest
```
