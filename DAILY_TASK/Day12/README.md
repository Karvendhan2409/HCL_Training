# Day 12 - NGO Donation & Volunteer Management

A plain Java console application for two core NGO workflows:

1. Record a donor's contribution, including amount, date, optional campaign, and payment method.
2. Register a volunteer for an event with a role and planned hours.

The app validates input, rejects non-positive amounts and hours, prevents duplicate volunteer registrations for an event, and enforces event capacity. Demo events are provided in memory. Data lasts only for the current run; this exercise does not include a database, online payments, or account authentication.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day12/*.java
java -cp out Day12.NgoManagementDemo
```

Choose option `3` to review donations, their total, and volunteer assignments entered during the current run.

## Verify

```powershell
javac -d out DAILY_TASK/Day12/*.java
java -cp out Day12.NgoManagementServiceTest
```
