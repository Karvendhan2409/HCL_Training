# Assignment 8 - Defect and Quality Summary

## Automated tests

Command: `mvn clean verify`

- **13 tests passed; 0 failures, 0 errors, 0 skipped.**
- The suite covers all six requested grade boundaries, invalid marks, mocked repository interactions, valid and invalid REST requests, and missing students.
- Mockito emitted a non-failing dynamic-agent self-attachment warning on Java 21; revisit this when upgrading the test toolchain.

## Coverage

JaCoCo 0.8.12 reports:

- **Instructions:** 96% (150 of 155 covered)
- **Lines:** 94% (32 of 34 covered)
- **Branches:** 100% (8 of 8 covered)
- **Classes:** 100% (10 of 10 covered)

The uncovered application bootstrap code is `main()`: Spring's test harness starts the application context directly instead of invoking the command-line entry point.

Coverage shows which instrumented code executed. It does not prove that assertions reflect every requirement, that untested inputs are correct, or that production infrastructure and dependencies behave as expected.

## Static analysis

SpotBugs 4.8.6.6 ran with maximum analysis effort and the Low threshold:

| Severity | Findings |
|---|---:|
| High (P1) | 0 |
| Medium (P2) | 0 |
| Low (P3) | 0 |

No defects were reported in the scanned application bytecode. A clean SpotBugs scan is not proof that the application is defect-free; it cannot detect every logical, requirements, runtime, or security issue. Raw XML results are generated under `target/spotbugs/spotbugsXml.xml`.
