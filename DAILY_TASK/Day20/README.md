# Day 20 - E-commerce Reporting Queries

This exercise creates a MySQL `ecommerce_reporting` database with customers,
employees, suppliers, categories, products, orders, and order items.

## Run the exercise

From MySQL:

```sql
SOURCE path/to/ecommerce_reporting.sql;
```

Or from a terminal:

```powershell
mysql -u <username> -p < ecommerce_reporting.sql
```

The script drops and recreates `ecommerce_reporting`, so run it only when that
database can be replaced.

## Reporting questions

1. Find customers with no orders using `LEFT JOIN` and `IS NULL`.
2. Report revenue per category.
3. Find categories whose average order value exceeds 3,000 using `HAVING`.
4. Display employee-manager pairs with a self join.
5. Produce a complete list of product and supplier names using `UNION`.
6. Rank customers by total revenue.
7. Report monthly revenue for 2026.
8. Find the five best-selling products by quantity.
9. Count orders by status.
10. Find low-stock products and their supplier details.
