# Assignment 1: Student Filter with Functional Interfaces

## Assignment

1. Create a `Student` class or record with student ID, name, and marks. Store at least ten students in a collection.
2. Use `Predicate` to filter students who scored 50 or above. Use `Function` to convert each student into a display string and `Consumer` to print the result.

## Files

- `Student.java`: student record with ID, name, and marks.
- `StudentData.java`: collection of ten sample students.
- `StudentReport.java`: predicate filter and function-to-consumer display pipeline.
- `sample-output.txt`: example console output.
- `explanation.md`: short explanation of the solution.

## Run

From this directory, compile and run with JDK 16 or newer:

```text
javac Student.java StudentData.java StudentReport.java
java StudentReport
```