# Day 15 - Subscription Calculator

This plain Java `java.time` demo calculates subscription expiry dates with
calendar months, signed days remaining, grace-period end dates, and status
(`ACTIVE`, `GRACE_PERIOD`, or `EXPIRED`). It also converts a timestamp between
UTC and IST (`Asia/Kolkata`) while preserving the instant.

The lookup service returns `Optional<Subscription>` for searches and uses
`orElseThrow` with `SubscriptionNotFoundException` for required lookups. The
demo uses a fixed as-of date so its output is repeatable.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Day15/*.java
java -cp out Day15.SubscriptionCalculatorDemo
```

## Verify

```powershell
javac -d out DAILY_TASK/Day15/*.java
java -cp out Day15.SubscriptionCalculatorDemoTest
```
