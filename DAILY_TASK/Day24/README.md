# Day 24 - A2 SQL Practical (NGO Project Schema)

This 2.5-hour A2 SQL practical uses the exact 9-table schema from the **NGO
Donation & Volunteer Management** project
([V1__create_ngo_schema.sql](../../PROJECT/backend/src/main/resources/db/migration/V1__create_ngo_schema.sql)
and [V3__add_notifications.sql](../../PROJECT/backend/src/main/resources/db/migration/V3__add_notifications.sql))
and solves 10 trainer-given business questions along with A2 rubric checks for
views, index usage (`EXPLAIN`), constraints, and transactional safety.

## Files

- [ngo_a2_sql_practical.sql](./ngo_a2_sql_practical.sql): Full MySQL 8.4 script creating `ngo_a2_practical`, loading the deterministic multi-edge-case seed dataset, running all 10 business queries, creating `v_campaign_fundraising_summary`, running `EXPLAIN`, probing constraints via a stored procedure, and demonstrating `START TRANSACTION` + `FOR UPDATE` + `ROLLBACK`.
- [NgoA2SqlVerifier.java](./NgoA2SqlVerifier.java): Automated JDBC verifier (H2 in `MODE=MySQL`) that asserts every row returned by all 10 queries, the reporting view, index usage in `EXPLAIN`, constraint rejections, and transaction rollback.

## A2 SQL Rubric Coverage

| Rubric Area | Implementation |
| --- | --- |
| Schema & Constraints | Exact 9 NGO tables (`users`, `volunteer_profiles`, `skills`, `volunteer_skills`, `campaigns`, `donations`, `events`, `event_registrations`, `notifications`) with PK/FK/UNIQUE/CHECK constraints |
| Joins & Null Handling | `LEFT JOIN`, self-join via `users`, `COALESCE`, nullable `campaign_id` (unrestricted donations) |
| Aggregation & Filtering | `GROUP BY`, `HAVING`, conditional `SUM(CASE ...)`, `COUNT(DISTINCT ...)`, `NULLIF` |
| Set Ops, Subqueries & Windows | `UNION`, scalar subquery (`AVG`), `NOT EXISTS`, `DENSE_RANK() OVER (...)`, `SUM(...) OVER ()` |
| Views, Indexes & Transactions | `v_campaign_fundraising_summary`, `EXPLAIN` on `idx_donations_donor_donated_at`, `SELECT ... FOR UPDATE` + `ROLLBACK` |

## 10 Trainer-Given Business Questions & Verified Answers

1. **Donors with zero confirmed donations** (`LEFT JOIN` + `HAVING SUM(CASE ...) = 0`):
   Returns `Arjun Menon` (`1` refunded attempt) and `Sneha Kulkarni` (`0` attempts).
2. **Campaign fundraising progress** (`LEFT JOIN` + `COALESCE` + % of target):
   - `Clean Water Wells`: `22500.00` (`56.25%`)
   - `Community Food Garden`: `17500.00` (`70.00%`)
   - `Winter Blanket Drive`: `10500.00` (`105.00%`)
   - `Back-to-School Kits`: `0.00` (`0.00%`)
3. **High-performing campaigns (`>= 15,000` raised and `>= 10,000` average confirmed gift)** (`HAVING`):
   Returns `Clean Water Wells` (`2` gifts, `22500.00`, avg `11250.00`).
4. **Volunteer approval audit** (self-join through `users`):
   Lists all 4 volunteer profiles with their approver's name and role (`Pending Review` / `UNASSIGNED` for `Rohan Das`).
5. **Unified NGO initiative directory** (`UNION`):
   Combines 4 `Campaign` rows and 4 `Event` rows with status and owner/coordinator name.
6. **Donor spend ranking and share of total confirmed giving** (`DENSE_RANK() OVER` + `SUM() OVER ()`):
   1. `Ananya Rao` (`2` gifts, `23000.00`, `43.40%`)
   2. `Vikram Mehta` (`2` gifts, `17500.00`, `33.02%`)
   3. `Jordan Donor` (`2` gifts, `12500.00`, `23.58%`)
7. **Monthly confirmed donation trend for 2027**:
   - `2027-01`: `1` gift, `1` donor, `5000.00`, avg `5000.00`
   - `2027-02`: `2` gifts, `2` donors, `27500.00`, avg `13750.00`
   - `2027-03`: `3` gifts, `3` donors, `20500.00`, avg `6833.33`
8. **Event capacity utilization and volunteer attendance rate**:
   - `Winter Coat Sorting`: cap `15`, approved `1`, remaining `14`, present `1` (`100.00%`)
   - `Garden Build Day`: cap `20`, approved `2`, remaining `18`, present `1` (`50.00%`)
   - `Water Pump Survey`: cap `2`, approved `2`, remaining `0`, present `0` (`0.00%`)
   - `Spring Donor Gala`: cap `50`, approved `0`, remaining `50`, present `0` (`0.00%`)
9. **Confirmed donations above the overall average (`8833.33`)**:
   Returns donations `#3` (`15000.00`), `#2` (`12500.00`), and `#5` (`10500.00`).
10. **Approved volunteers with zero approved event registrations** (`NOT EXISTS` + `GROUP_CONCAT`):
    Returns `Meera Iyer` with verified skills `Event Planning, First Aid`.

## Run and Verify

Run the full script in MySQL 8.4:

```powershell
mysql -u <username> -p < DAILY_TASK/Day24/ngo_a2_sql_practical.sql
```

Or run the automated verification suite from the repository root:

```powershell
javac -d out DAILY_TASK/Day24/NgoA2SqlVerifier.java
java -cp "out;$env:USERPROFILE\.m2\repository\com\h2database\h2\2.3.232\h2-2.3.232.jar" Day24.NgoA2SqlVerifier
```
