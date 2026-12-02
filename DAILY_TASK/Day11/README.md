# Day 11 - Prompt & Review Drill

This exercise compares two `Student` POJO outputs from different prompts, then
demonstrates a reviewed `StudentService` with checks for the issues in the log.

## Run

From the project root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day11/Student.java DAILY_TASK/Day11/VaguePromptStudent.java DAILY_TASK/Day11/StudentService.java DAILY_TASK/Day11/PromptReviewDrill.java
java -cp out Day11.PromptReviewDrill
```

## Prompt comparison

**Vague prompt**

> Create a Student POJO in Java.

This leaves the fields, validation, mutability, and service expectations
unspecified. The simple [VaguePromptStudent.java](./VaguePromptStudent.java)
illustrates a plausible but under-specified result: public mutable `name` and
`age` fields with no validation.

**Specific prompt**

> Create an immutable Java Student POJO with a positive integer ID, a nonblank
> name, an email with exactly one `@` and a domain dot, and a finite grade from
> 0 through 100. Use private final fields, an all-arguments constructor, and
> public getters. Trim the name and email, reject invalid values with
> IllegalArgumentException, and provide a readable toString().

The resulting [Student.java](./Student.java) makes those requirements explicit
and checks them at construction.

| Area | Vague prompt result | Specific prompt result |
| --- | --- | --- |
| Fields | Name and age chosen implicitly | ID, name, email, and grade specified |
| Encapsulation | Public mutable fields | Private final fields and getters |
| Invalid data | No rules | Constructor rejects invalid values |
| Maintenance | Callers can change data freely | Immutable, validated object |

## StudentService review log

| # | Issue found | Fix applied | Verification |
| --- | --- | --- | --- |
| 1 | Null students could enter the service | `registerStudent` rejects null explicitly | Null registration must throw `NullPointerException` |
| 2 | Invalid or non-positive IDs could be used | `Student` constructor and service ID operations validate positive IDs | ID `0` must be rejected |
| 3 | Duplicate IDs could silently replace existing students | `putIfAbsent` rejects duplicate registrations | Registering the same ID twice must fail |
| 4 | Blank names could be stored | Constructor rejects blank names and trims accepted names | Constructor validation |
| 5 | Malformed email values could be stored | Constructor checks the email shape and trims accepted email | Constructor validation |
| 6 | Grades could be out of range or non-finite | Constructor accepts only finite grades from 0 to 100 | Grade `101` must be rejected |
| 7 | Student lookup could require scanning every entry | A map keyed by ID provides direct lookup | Registered ID lookup must succeed |
| 8 | Callers could modify the service's collection | `getAllStudents` returns a sorted, unmodifiable snapshot | Clearing the returned list must fail |

The demo runs the service checks and prints a success message only when all
expected behaviors pass.
