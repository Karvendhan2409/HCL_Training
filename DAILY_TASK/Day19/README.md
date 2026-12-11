# Day 19 - Employee and Department Filtering

This exercise creates a MySQL `employee_directory` database with:

- 6 departments
- 30 employees
- a foreign key from employees to departments
- 12 filtering, sorting, and aggregation queries
- a safe transaction-based update demonstration

## Run the exercise

From MySQL:

```sql
SOURCE path/to/employees_departments.sql;
```

Or from a terminal:

```powershell
mysql -u <username> -p < employees_departments.sql
```

The script drops and recreates `employee_directory`, so run it only when that
database can be replaced.

## Questions covered

1. Find salaries between 70,000 and 90,000.
2. Find names beginning with `A`.
3. Find employees in Engineering, Finance, or Sales.
4. Find salaries above 80,000 in descending order.
5. Find employees hired from 2022 onward.
6. Find names containing `a`.
7. Find employees in departments 10 or 20 whose salary is below 75,000.
8. Find employees hired before 2021 and sort by name.
9. Find names ending with `a`.
10. Find departments with an employee earning at least 100,000.
11. Find the five highest-paid employees.
12. Summarize employee count and average salary by department.

## Safe update practice

The final transaction selects employee `1`, updates it by primary key, displays
the temporary result, and rolls back. The final query confirms that the salary
was restored. This avoids accidental updates to every row and demonstrates
transaction rollback.
