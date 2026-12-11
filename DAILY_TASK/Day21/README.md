# Day 21 - Constraints, Indexes, Views, and Cascades

This exercise extends the Day 20 `ecommerce_reporting` database.

## Run the exercise

Run the Day 20 script first, then execute:

```sql
SOURCE path/to/ecommerce_constraints_reporting.sql;
```

Or from a terminal:

```powershell
mysql -u <username> -p < ecommerce_constraints_reporting.sql
```

## What the script demonstrates

- Adds named checks for customer names, product names, order status, order
  dates, and item quantities.
- Uses a stored procedure to attempt invalid inserts and records whether each
  constraint rejected the statement.
- Displays `EXPLAIN` before and after adding the composite index
  `(customer_id, order_date)` on `orders`.
- Creates `customer_revenue_report`, which includes customers with no orders
  and reports zero revenue for them.
- Changes customer and order foreign keys to cascade deletes.
- Deletes customer `1` inside a transaction, shows that its orders and line
  items disappear, then rolls back to restore the sample data.

The script is designed to run once after the Day 20 database has been created.
