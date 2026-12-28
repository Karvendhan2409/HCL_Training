# Assignment 8 - Backend Testing and Code Quality

A standalone Java 21 / Spring Boot API that demonstrates grade calculation, repository-backed service tests, REST endpoint tests, coverage reporting, and a static-analysis scan.

## Grade rules and API

| Marks | Grade |
|---:|:---|
| 0-49 | F |
| 50-74 | B |
| 75-100 | A |

`POST /api/students/{studentId}/grade` accepts `{"marks": 75}` and returns student details with the grade. Marks outside 0-100 are rejected with HTTP 400; an unknown student returns HTTP 404. The in-memory repository is seeded with students 1 (Asha) and 2 (Ravi), so no database is required.

Run the API locally:

```powershell
mvn spring-boot:run
```

## Tests and reports

Run the automated tests and quality scan, and produce reports:

```powershell
mvn clean verify
```

The build runs JUnit 5 parameterized tests for marks **0, 49, 50, 74, 75, and 100**, invalid-mark tests, Mockito service tests that verify repository interactions, and MockMvc endpoint tests. Generated deliverables are kept under `reports/`:

- `reports/tests/`: Surefire text test summaries. XML results are generated locally but excluded from source control because Surefire captures runner-specific environment details in them.
- `reports/coverage/index.html`: browsable JaCoCo coverage report; `reports/coverage/jacoco.xml` is the machine-readable report.
- `target/spotbugs/spotbugsXml.xml`: raw SpotBugs results (generated locally and not intended for source control).
- `reports/quality-summary.md`: summarized results and severity classification.

## Coverage and quality interpretation

Coverage measures which instrumented code lines and branches ran during the tests. It helps find unexercised code, but it does **not** prove that assertions are correct, requirements are complete, every input is safe, or production dependencies and infrastructure work correctly. High coverage is not equivalent to correctness.

SpotBugs statically checks compiled bytecode for patterns associated with potential defects. Findings are classified by severity (High, Medium, Low); no findings does not prove the code is bug-free and does not replace review, tests, or security analysis. See `reports/quality-summary.md` for the run's actual results.
