package Mock3;

import java.util.List;
import java.util.Locale;

public class InheritancePolymorphismDemo {
    public static void main(String[] args) {
        List<Employee> employees = List.of(
                new SalariedEmployee("E101", "Morgan Lee", 5_000.00, 0.10),
                new HourlyEmployee("E102", "Jordan Rivera", 25.00, 40));

        System.out.println("Employee payroll");
        for (Employee employee : employees) {
            System.out.println("\n" + employee.summary());
            System.out.println(employee.payStatement());
            System.out.printf("Pay with $100 extra: $%.2f%n",
                    employee.calculatePay(100.00));
            if (employee instanceof BonusEligible bonusEligible) {
                System.out.printf("Bonus: $%.2f%n", bonusEligible.calculateBonus());
            }
        }

        double totalPayroll = employees.stream()
                .mapToDouble(Employee::calculatePay)
                .sum();
        System.out.printf("%nTotal payroll: $%.2f%n", totalPayroll);
    }
}

interface Payable {
    double calculatePay();

    default String payStatement(String employeeName) {
        if (employeeName == null || employeeName.isBlank()) {
            throw new IllegalArgumentException("Employee name must not be blank");
        }
        return String.format(Locale.ROOT, "%s: $%.2f",
                employeeName.strip(), calculatePay());
    }
}

interface BonusEligible {
    double calculateBonus();
}

abstract class Employee implements Payable {
    private final String id;
    private final String name;

    Employee(String id, String name) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Employee ID must not be blank");
        }
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Employee name must not be blank");
        }
        this.id = id.strip();
        this.name = name.strip();
    }

    String id() {
        return id;
    }

    String name() {
        return name;
    }

    abstract String role();

    String summary() {
        return role() + " employee: " + name + " (" + id + ")";
    }

    String payStatement() {
        return Payable.super.payStatement(name);
    }

    double calculatePay(double additionalPay) {
        if (!Double.isFinite(additionalPay) || additionalPay < 0) {
            throw new IllegalArgumentException("Additional pay must be finite and non-negative");
        }
        return calculatePay() + additionalPay;
    }
}

final class SalariedEmployee extends Employee implements BonusEligible {
    private final double monthlySalary;
    private final double bonusRate;

    SalariedEmployee(String id, String name, double monthlySalary, double bonusRate) {
        super(id, name);
        if (!Double.isFinite(monthlySalary) || monthlySalary < 0) {
            throw new IllegalArgumentException("Monthly salary must be finite and non-negative");
        }
        if (!Double.isFinite(bonusRate) || bonusRate < 0 || bonusRate > 1) {
            throw new IllegalArgumentException("Bonus rate must be between 0 and 1");
        }
        this.monthlySalary = monthlySalary;
        this.bonusRate = bonusRate;
    }

    @Override
    public double calculatePay() {
        return monthlySalary;
    }

    @Override
    public double calculateBonus() {
        return monthlySalary * bonusRate;
    }

    @Override
    String role() {
        return "Salaried";
    }
}

final class HourlyEmployee extends Employee {
    private final double hourlyRate;
    private final double hoursWorked;

    HourlyEmployee(String id, String name, double hourlyRate, double hoursWorked) {
        super(id, name);
        if (!Double.isFinite(hourlyRate) || hourlyRate < 0) {
            throw new IllegalArgumentException("Hourly rate must be finite and non-negative");
        }
        if (!Double.isFinite(hoursWorked) || hoursWorked < 0) {
            throw new IllegalArgumentException("Hours worked must be finite and non-negative");
        }
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }

    @Override
    public double calculatePay() {
        return hourlyRate * hoursWorked;
    }

    @Override
    String role() {
        return "Hourly";
    }
}
