# Assignment 4 - Maven, IDE, and Debugging

## Student details

- Name: [Your name]
- Roll number: [Your roll number]
- Assignment: 4

## Problem statement

Create a standard Maven Java project, use an external dependency, run the Maven
compile/test/package phases, debug a logical defect with a breakpoint and
variable inspection, and analyze a stack trace.

## Approach and implementation

This project calculates a student's average from a list of marks. The
`GradeCalculator` validates the student name and marks, and `GradeReportApp`
prints a formatted result. Apache Commons Lang is used by production code for
`StringUtils.isBlank`, which correctly detects null, empty, and whitespace-only
names without duplicating string-validation logic. JUnit Jupiter is included
only for automated tests.

The initial implementation used integer division for the average. The debugging
report describes how to reproduce the defect in an IDE and inspect the relevant
variables. The final implementation converts the total to `double` before
division.

## Standard Maven structure

```text
Assignment 4/
├── pom.xml
├── src/
│   ├── main/java/com/example/assignment4/
│   │   ├── GradeCalculator.java
│   │   ├── GradeReportApp.java
│   │   └── StackTraceDemo.java
│   └── test/java/com/example/assignment4/
│       └── GradeCalculatorTest.java
├── debugging-report.md
├── maven-evidence.txt
├── program-output.txt
└── stack-trace.txt
```

## Build, test, and run

From this directory, run:

```shell
mvn compile
mvn test
mvn package
java -cp "target/classes;C:\Users\<username>\.m2\repository\org\apache\commons\commons-lang3\3.14.0\commons-lang3-3.14.0.jar" com.example.assignment4.GradeReportApp
```

Maven phase output and the application output are recorded in
[`maven-evidence.txt`](maven-evidence.txt) and
[`program-output.txt`](program-output.txt). The package phase creates
`target/assignment-4-debugging-1.0.0.jar`.

## Debugging and stack-trace evidence

See [`debugging-report.md`](debugging-report.md) for the defect, breakpoint
location, values to inspect, correction, and stack-trace analysis.
[`stack-trace.txt`](stack-trace.txt) contains the trace produced by running
`StackTraceDemo`; the exception is intentional for this exercise.

## Learning reflection

Maven's standard source layout makes compilation and testing repeatable.
Inspecting operand types at the division expression reveals why assigning an
integer result to a `double` does not restore the discarded fractional part.
The stack trace also shows how to follow a failure from the throwing method
back to the caller.
