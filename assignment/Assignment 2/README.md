# Assignment 2 - Modern Java (8-21)

## Requirements

1. Use a stream pipeline to calculate the number of passed students, highest mark, and average mark.
2. Use `Optional` to safely handle a student search that may return no result.
3. Create a text-block-based report and use a switch expression to map marks to grades.

## Files

- `Student.java`: student record with mark validation and a switch-expression grade.
- `StudentData.java`: sample collection of ten students.
- `StudentReport.java`: stream statistics, Optional search, and text-block report.
- `sample-output.txt`: expected console output.
- `explanation.md`: explanation of functional interfaces and stream operations.

## Run

From this directory, compile and run with JDK 17 or newer:

```text
javac Student.java StudentData.java StudentReport.java
java StudentReport
```
