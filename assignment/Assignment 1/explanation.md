# Assignment 1: Modern Java (8-21)

## Overview

This program stores ten students in an immutable `List`. Each `Student` is a Java record containing an ID, name, and mark. Its compact constructor rejects blank names and marks outside the 0-100 range. The `grade()` method uses a switch expression to map marks to letter grades: 90-100 is A, 80-89 is B, 70-79 is C, 60-69 is D, and below 60 is F.

## Functional interfaces

- `Predicate<Student>` represents a true/false test. `PASSED` returns true for marks of 50 or more, and `filter(PASSED)` keeps only those students.
- `Function<Student, String>` transforms each student into a formatted display line. `map(toDisplayString)` applies that conversion to the filtered stream.
- `Consumer<String>` represents an action that accepts a value and returns nothing. `forEach(printLine)` prints each display line; the same consumer prints a found student's details.

These are standard functional interfaces from `java.util.function`. Lambdas and a method reference (`System.out::println`) provide their behavior without creating separate implementation classes.

## Stream operations and safe search

The display pipeline uses `stream()`, `filter()`, `map()`, and `forEach()`. A second pipeline filters and counts passed students with `count()`. A numeric pipeline uses `mapToInt()` and `summaryStatistics()` to get the highest mark and average across all ten students. The average is 67.10 and the passing count is 8.

The ID lookup also uses a stream and `findFirst()`, which returns `Optional<Student>`. `ifPresentOrElse()` handles either outcome explicitly, so a missing ID does not cause a null access or exception.

The multiline summary is created with a Java text block and formatted with the calculated values. Text blocks and switch expressions are supported in Java 17 and later; this submission was checked with Java 21.

## Compile and run

From the `assignment` folder, run:

```text
javac Student.java StudentData.java StudentReport.java
java StudentReport
```

The expected console output is in `sample-output.txt`.