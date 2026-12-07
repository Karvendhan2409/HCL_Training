# Mock 3 - Inheritance and Polymorphism

This runnable payroll example demonstrates:

- The `Payable` and `BonusEligible` interfaces, including a default interface method.
- The abstract `Employee` base class and `SalariedEmployee`/`HourlyEmployee`
  inheritance hierarchy.
- Method overriding for pay calculations and employee roles.
- Method overloading with `calculatePay()` and `calculatePay(additionalPay)`.
- Runtime polymorphism when one `List<Employee>` calculates pay for both employee types.
- Constructor and method validation for invalid names and pay values.

## Run

From the repository root in PowerShell:

```powershell
javac -d out DAILY_TASK/Mock3/*.java
java -cp out Mock3.InheritancePolymorphismDemo
```

## Verify

```powershell
javac -d out DAILY_TASK/Mock3/*.java
java -cp out Mock3.InheritancePolymorphismDemoTest
```
