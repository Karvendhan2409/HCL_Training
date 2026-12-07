package Mock3;

import java.util.List;

public class InheritancePolymorphismDemoTest {
    public static void main(String[] args) {
        verifyOverriddenPayCalculations();
        verifyOverloadedCalculationAndInterfaces();
        verifyPolymorphicPayroll();
        verifyInputValidation();
        System.out.println("Inheritance and polymorphism checks passed.");
    }

    private static void verifyOverriddenPayCalculations() {
        Employee salaried = new SalariedEmployee("E101", "Morgan Lee", 5_000.00, 0.10);
        Employee hourly = new HourlyEmployee("E102", "Jordan Rivera", 25.00, 40);
        check(salaried.calculatePay() == 5_000.00,
                "Salaried employee should return monthly salary");
        check(hourly.calculatePay() == 1_000.00,
                "Hourly employee should return rate multiplied by hours");
    }

    private static void verifyOverloadedCalculationAndInterfaces() {
        Employee employee = new HourlyEmployee("E102", "Jordan Rivera", 25.00, 40);
        check(employee.calculatePay(100.00) == 1_100.00,
                "Overloaded calculation should add extra pay");
        check(employee.payStatement().equals("Jordan Rivera: $1000.00"),
                "Payable default method should format the pay statement");

        BonusEligible bonusEligible =
                new SalariedEmployee("E101", "Morgan Lee", 5_000.00, 0.10);
        check(bonusEligible.calculateBonus() == 500.00,
                "Salaried employee should calculate its bonus");
    }

    private static void verifyPolymorphicPayroll() {
        List<Employee> employees = List.of(
                new SalariedEmployee("E101", "Morgan Lee", 5_000.00, 0.10),
                new HourlyEmployee("E102", "Jordan Rivera", 25.00, 40));
        double total = employees.stream().mapToDouble(Employee::calculatePay).sum();
        check(total == 6_000.00, "Base-class references should dispatch overridden pay methods");
    }

    private static void verifyInputValidation() {
        expectIllegalArgument(() -> new HourlyEmployee("E1", " ", 20.00, 10));
        expectIllegalArgument(() -> new HourlyEmployee("E1", "Alex", -1.00, 10));
        expectIllegalArgument(() -> new SalariedEmployee("E2", "Sam", 1_000.00, 1.1));
        expectIllegalArgument(() -> new HourlyEmployee("E3", "Alex", 20.00, 10)
                .calculatePay(-5.00));
    }

    private static void expectIllegalArgument(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException exception) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }
}
