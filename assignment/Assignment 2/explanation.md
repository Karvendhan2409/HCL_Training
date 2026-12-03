# Assignment 2 - Functional Interfaces and Streams

The program creates an immutable list of ten `Student` records. The record
validates student IDs, names, and marks. Its `grade()` method uses a switch
expression to map marks to letter grades: 90-100 is A, 80-89 is B, 70-79 is C,
60-69 is D, and below 60 is F.

## Functional interfaces

- `Predicate<Student>` represents a true/false test. `PASSED` checks whether a
  student's marks are at least 50.
- `Function<Student, String>` transforms a student into a formatted display
  string. A method reference points to `formatStudent`.
- `Consumer<String>` accepts a string and prints it. `System.out::println`
  supplies the printing behavior.

These standard interfaces from `java.util.function` let the stream pipeline
filter, transform, and consume values without defining separate implementation
classes.

## Stream operations and Optional

The report uses `stream()`, `filter()`, and `count()` to calculate the number of
passed students. A second numeric stream uses `mapToInt(Student::marks)` and
`summaryStatistics()` to get the highest mark and average across the collection.
The output for this sample is 8 passed students, a highest mark of 100, and an
average of 67.10.

`findStudentById` returns `Optional<Student>` from `findFirst()`. The search for
ID 999 demonstrates the no-result case: `map()` formats a found student, while
`orElse()` provides a message when no student is present, avoiding null access.

The summary is created using a Java text block and formatted with the calculated
statistics. Records, text blocks, and switch expressions are supported by the
JDK 17 used for this submission.

## Compile and run

From this directory:

```text
javac Student.java StudentData.java StudentReport.java
java StudentReport
```

The expected console output is in `sample-output.txt`.
