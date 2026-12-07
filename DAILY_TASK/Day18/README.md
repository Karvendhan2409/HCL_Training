# Day 18 - Normalisation Workshop

This workshop starts with [college_registrations_flat.csv](./college_registrations_flat.csv),
where each registration row repeats student, course, faculty, and fee details.
The normalized schema and sample inserts are in [schema.sql](./schema.sql).

## Assumptions and keys

- Each spreadsheet row represents one student registered in one course. If a
  source spreadsheet has multiple courses in one cell, split that cell into
  separate rows before applying the steps below.
- A student can register for a given course only once; therefore
  `(student_id, course_id)` is the registration key.
- Each course has one assigned faculty member and one standard course fee.
  `course_fee` is the published course fee, not an individual payment or
  discount.
- Student and faculty email addresses are unique in this sample.

The functional dependencies are:

```text
student_id                   -> student_name, student_email
course_id                    -> course_name, faculty_id, course_fee
faculty_id                   -> faculty_name, faculty_email
(student_id, course_id)      -> registration_date
```

## Step-by-step normalisation

### Starting point: flat worksheet

The CSV repeats student information for every course and repeats course and
faculty information for every registration. These repetitions can cause update,
insert, and delete anomalies.

### 1NF

Make every cell atomic and keep one student-course registration per row. The
provided CSV is already in this 1NF shape. A comma-separated list of courses in
one cell would not be atomic and must be expanded to one row per course.

### 2NF

The natural key is the composite `(student_id, course_id)`. Student attributes
depend only on `student_id`, and course attributes depend only on `course_id`,
so they are partial dependencies on the composite key. Move them out of the
registration relation:

```text
STUDENTS(student_id, student_name, student_email)
COURSES_2NF(course_id, course_name, faculty_id, faculty_name, faculty_email, course_fee)
REGISTRATIONS(student_id, course_id, registration_date)
```

The registration relation now contains only its key and the date that depends
on the full student-course pair.

### 3NF

`COURSES_2NF` still has a transitive dependency:
`course_id -> faculty_id -> faculty_name, faculty_email`. Move faculty details
to their own relation and reference that relation from `courses`. The final
tables are `students`, `faculty`, `courses`, and `registrations`, defined in
`schema.sql`.

The `course_fee` remains in `courses` because it depends directly on
`course_id`. The registration table links students and courses and stores the
registration date.

## ER diagram

```mermaid
erDiagram
    STUDENTS ||--o{ REGISTRATIONS : makes
    COURSES ||--o{ REGISTRATIONS : includes
    FACULTY ||--o{ COURSES : teaches

    STUDENTS {
        varchar student_id PK
        varchar student_name
        varchar student_email UK
    }

    FACULTY {
        varchar faculty_id PK
        varchar faculty_name
        varchar faculty_email UK
    }

    COURSES {
        varchar course_id PK
        varchar course_name
        varchar faculty_id FK
        decimal course_fee
    }

    REGISTRATIONS {
        varchar student_id PK, FK
        varchar course_id PK, FK
        date registration_date
    }
```

`REGISTRATIONS` has a composite primary key of `(student_id, course_id)`.
`schema.sql` includes the normalized sample data corresponding to the CSV.
