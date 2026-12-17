# Day 23 - Stream Pipelines and SQL Reports Verification

This exercise pairs 3 Java 21 Stream pipelines and 3 MySQL 8.4 reporting queries
against a shared retail analytics test dataset with hand-calculated known
answers. Both the initial Copilot drafts (with reproducible defects) and the
corrected versions are included and verified.

## Files

- [OrderModels.java](./OrderModels.java): Immutable records and domain helpers (`Order`, `OrderItem`, `Customer`, `Product`, `CustomerSpend`, `MonthlySummary`).
- [OrderDataset.java](./OrderDataset.java): Deterministic test dataset (5 customers, 5 products, 7 orders across `DELIVERED`, `SHIPPED`, `CANCELLED`, and `RETURNED` statuses).
- [InitialCopilotStreamPipelines.java](./InitialCopilotStreamPipelines.java): Initial Copilot stream implementations before verification.
- [StreamPipelines.java](./StreamPipelines.java): Corrected and verified stream pipelines.
- [StreamPipelinesDemo.java](./StreamPipelinesDemo.java): Prints initial vs. corrected outputs for all 3 stream pipelines.
- [StreamPipelinesTest.java](./StreamPipelinesTest.java): Asserts both the exact known answers for corrected pipelines and the reproduced bugs in initial drafts.
- [retail_reports.sql](./retail_reports.sql): MySQL 8.4 database script (`retail_analytics_lab`) with schema, test data, and the 3 corrected SQL reports.
- [SqlReportsVerifier.java](./SqlReportsVerifier.java): Verifies both the 3 initial buggy SQL queries and the 3 corrected SQL reports against H2 in `MODE=MySQL`.
- [COPILOT_ERROR_LOG.md](./COPILOT_ERROR_LOG.md): Full record of written requirements, prompts, initial code, observed errors, root causes, and corrected versions.

## Known-Answer Summary

| Check | Expected Known Answer |
| --- | --- |
| Stream 1: Net revenue by category | `Books=2320.00`, `Electronics=8200.00`, `Home=3000.00` |
| Stream 2: Top 3 customers | `C1 (7420.00, 2)`, `C3 (2700.00, 1)`, `C2 (1800.00, 1)` |
| Stream 3: Monthly summaries | `2026-10` (2 orders, 4 units, 7420.00), `2026-11` (3 orders, 6 units, 6100.00) |
| SQL 1: Customer lifetime spend | All 5 customers including `C5 Leena Das` (`0`, `0.00`) |
| SQL 2: Category share | `Electronics` 60.65%, `Home` 22.19%, `Books` 17.16%, `Furniture` 0.00% |
| SQL 3: Above-average orders (`> 2704.00`) | `O102` (`4000.00`), `O101` (`3420.00`) |

## Run and Verify

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day23/*.java
java -cp out Day23.StreamPipelinesDemo
java -cp out Day23.StreamPipelinesTest
```

Verify the SQL reports with H2 (MySQL compatibility mode):

```powershell
java -cp "out;$env:USERPROFILE\.m2\repository\com\h2database\h2\2.3.232\h2-2.3.232.jar" Day23.SqlReportsVerifier
```

Or run the SQL script directly in MySQL 8.4:

```powershell
mysql -u <username> -p < DAILY_TASK/Day23/retail_reports.sql
```
