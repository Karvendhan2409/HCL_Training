# Assignment 1: Student Filter with Functional Interfaces

## Overview

The program stores ten students in a `List`. Each `Student` record contains a student ID, name, and marks, and validates that the name is not blank and marks are between 0 and 100.

## Filter and display pipeline

- `Predicate<Student>` checks whether marks are at least 50. The stream's `filter` operation retains only matching students.
- `Function<Student, String>` converts each retained student into an ID, name, and marks display line. The stream's `map` operation applies this transformation.
- `Consumer<String>` accepts each display line and prints it. `System.out::println` is used as the consumer.

The pipeline uses `stream()`, `filter()`, `map()`, and `forEach()`. It prints the eight students with marks of 50 or more.

## Compile and run

From this directory, run:

```text
javac Student.java StudentData.java StudentReport.java
java StudentReport
```

The expected console output is in `sample-output.txt`.