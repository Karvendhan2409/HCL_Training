# Day 23 - Copilot Prompt, Verification, and Error Log

All 3 Java Stream pipelines and 3 SQL reports were generated from written
requirements, verified against the deterministic test dataset defined in
[OrderDataset.java](./OrderDataset.java) and [retail_reports.sql](./retail_reports.sql),
and checked with [StreamPipelinesTest.java](./StreamPipelinesTest.java) and
[SqlReportsVerifier.java](./SqlReportsVerifier.java).

---

## Part A: Java Stream Pipelines

### Stream Pipeline 1: Recognized Net Revenue by Category

- **Written Requirement:** Exclude `CANCELLED` and `RETURNED` orders, apply each
  order's `discountPercent` proportionally to its line items
  (`quantity * unitPrice * (100 - discountPercent) / 100.0`), and return a
  category-to-net-revenue map sorted alphabetically by category name and rounded
  to 2 decimal places.
- **Prompt to Copilot:**
  > Write a Java Stream pipeline `netRevenueByCategory(List<Order> orders)` that
  > returns recognized net revenue per product category sorted alphabetically,
  > rounded to 2 decimals.
- **Known Answers:**
  - `Books = 2320.00` (`O101`: `800 * 0.90 = 720.00`; `O107`: `2 * 800 = 1600.00`; `O106` excluded)
  - `Electronics = 8200.00` (`O101`: `3000 * 0.90 = 2700.00`; `O102`: `4000.00`; `O105`: `1500.00`; `O103` excluded)
  - `Home = 3000.00` (`O104`: `2400 * 0.75 = 1800.00`; `O105`: `1200.00`)
- **Initial Copilot Code (`InitialCopilotStreamPipelines.netRevenueByCategory`):**
  ```java
  return orders.stream()
          .filter(order -> order.status() != OrderStatus.CANCELLED)
          .flatMap(order -> order.items().stream())
          .collect(Collectors.groupingBy(
                  item -> item.product().category(),
                  TreeMap::new,
                  Collectors.summingDouble(OrderItem::grossTotal)));
  ```
- **Observed Error:**
  - Actual output: `{Books=4800.0, Electronics=8500.0, Home=3600.0}`
  - Why it failed:
    1. Only excluded `CANCELLED`, leaving `RETURNED` order `O106` (`+2400.0` in `Books`).
    2. Flattened directly to `OrderItem`, losing the parent `order.discountPercent()` (`O101` 10% and `O104` 25% discounts ignored).
- **Corrected Version (`StreamPipelines.netRevenueByCategory`):**
  Filters with `order -> order.status().isRecognized()`, projects each `(category, netAmount)` using `item.grossTotal() * order.discountFactor()`, and rounds each category sum with `OrderModels::roundToTwoDecimals`.
  - Verified output: `{Books=2320.0, Electronics=8200.0, Home=3000.0}` (PASS).

---

### Stream Pipeline 2: Top-N Customers by Recognized Spend

- **Written Requirement:** Return the top `limit` customers by recognized net
  spend (`DELIVERED` and `SHIPPED` only), excluding customers with zero
  recognized spend, breaking ties alphabetically by `customerName`, and
  reporting accurate `recognizedOrderCount`. Validate `limit > 0`.
- **Prompt to Copilot:**
  > Write a Java Stream pipeline `topCustomersBySpend(List<Customer> customers, List<Order> orders, int limit)`
  > returning `CustomerSpend(customerId, customerName, recognizedOrderCount, totalNetSpend)`
  > sorted by spend descending and name ascending, excluding inactive customers.
- **Known Answers (`limit = 3`, and `limit = 10`):**
  - Top 3: `[C1 (Asha Nair, 2, 7420.00), C3 (Meera Shah, 1, 2700.00), C2 (Ravi Kumar, 1, 1800.00)]`
  - With `limit = 10`: 4 active customers (`C4` Nitin Rao = `1600.00`); `C5` Leena Das excluded.
- **Initial Copilot Code (`InitialCopilotStreamPipelines.topCustomersBySpend`):**
  Grouped all orders by `customerId` before filtering out `CANCELLED`/`RETURNED`, used `customerOrders.size()` for `recognizedOrderCount`, and omitted both zero-spend filtering and `limit <= 0` validation.
- **Observed Error:**
  - Actual output for `limit = 3`: Meera Shah (`C3`) reported `recognizedOrderCount=2` instead of `1` (`O106` `RETURNED` counted), and Ravi Kumar (`C2`) reported `recognizedOrderCount=2` instead of `1` (`O103` `CANCELLED` counted).
  - Actual output for `limit = 5`: returned 5 entries including `C5` Leena Das with `totalNetSpend=0.0`.
- **Corrected Version (`StreamPipelines.topCustomersBySpend`):**
  Filters `orders` by `isRecognized()` *before* grouping by `customerId`, filters `spend -> spend.recognizedOrderCount() > 0 && spend.totalNetSpend() > 0`, and validates `limit <= 0`.
  - Verified output: matches exact known answers for `limit = 3` and `limit = 10` (PASS).

---

### Stream Pipeline 3: Monthly Summaries with Distinct Sorted Products

- **Written Requirement:** Group recognized orders by `YearMonth` in
  chronological order (`TreeMap`), computing `orderCount`, `totalUnits` (sum of
  item quantities), `netRevenue`, and `distinctProductsSorted` (unique product
  names sorted alphabetically).
- **Prompt to Copilot:**
  > Write a Java Stream pipeline `monthlySummaries(List<Order> orders)` returning
  > a chronologically ordered map from `YearMonth` to `MonthlySummary(month, orderCount, totalUnits, netRevenue, distinctProductsSorted)`.
- **Known Answers:**
  - `2026-10`: `orderCount=2`, `totalUnits=4`, `netRevenue=7420.00`, `distinctProductsSorted=["Clean Code Book", "Laptop Stand", "Mechanical Keyboard"]`
  - `2026-11`: `orderCount=3`, `totalUnits=6`, `netRevenue=6100.00`, `distinctProductsSorted=["Clean Code Book", "Desk Lamp", "Laptop Stand"]`
- **Initial Copilot Code (`InitialCopilotStreamPipelines.monthlySummaries`):**
  Used `HashMap` instead of `TreeMap`, computed `order.items().size()` instead of summing `item.quantity()`, and collected product names with `.toList()` without `.distinct().sorted()`.
- **Observed Error:**
  - Iteration order was non-chronological (`2026-11` appeared before `2026-10` in `HashMap`).
  - `totalUnits` was undercounted (`3` instead of `4` for `2026-10`; `4` instead of `6` for `2026-11`).
  - `2026-11` product list was `[Desk Lamp, Laptop Stand, Desk Lamp, Clean Code Book]` (duplicate `Desk Lamp`, unsorted).
- **Corrected Version (`StreamPipelines.monthlySummaries`):**
  Uses `TreeMap::new`, flattens items to sum `OrderItem::quantity`, and applies `.distinct().sorted()` on product names.
  - Verified output: exact chronological keys, unit totals, revenues, and sorted unique product lists (PASS).

---

## Part B: SQL Reports

### SQL Report 1: Customer Lifetime Recognized Spend (Including Zero-Order Customers)

- **Written Requirement:** Return every customer (`customer_id`,
  `customer_name`, `tier`), their count of recognized orders (`DELIVERED`,
  `SHIPPED`), and `total_net_spend` rounded to 2 decimals (`0.00` when none),
  sorted by `total_net_spend DESC, customer_name ASC`.
- **Prompt to Copilot:**
  > Write a MySQL query showing every customer's recognized order count and
  > net spend (after order discount_percent), including customers with zero
  > recognized orders as 0.00.
- **Known Answers:**
  1. `('C1', 'Asha Nair', 'GOLD', 2, 7420.00)`
  2. `('C3', 'Meera Shah', 'GOLD', 1, 2700.00)`
  3. `('C2', 'Ravi Kumar', 'SILVER', 1, 1800.00)`
  4. `('C4', 'Nitin Rao', 'BRONZE', 1, 1600.00)`
  5. `('C5', 'Leena Das', 'SILVER', 0, 0.00)`
- **Initial Copilot SQL:**
  ```sql
  SELECT c.customer_id, c.customer_name, c.tier,
         COUNT(*) AS recognized_orders,
         ROUND(SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0), 2) AS total_net_spend
  FROM customers AS c
  LEFT JOIN orders AS o ON o.customer_id = c.customer_id
  LEFT JOIN order_items AS oi ON oi.order_id = o.order_id
  WHERE o.status IN ('DELIVERED', 'SHIPPED')
  GROUP BY c.customer_id, c.customer_name, c.tier
  ORDER BY total_net_spend DESC, c.customer_name ASC;
  ```
- **Observed Error:**
  - Returned only 4 rows (`C5` Leena Das was dropped because `WHERE o.status IN (...)` converted the `LEFT JOIN` into an `INNER JOIN`).
  - `COUNT(*)` counted joined order-item rows (`3` for Asha Nair instead of `2`; `2` for Meera Shah instead of `1`).
- **Corrected SQL (`retail_reports.sql` Report 1):**
  Moves `AND o.status IN ('DELIVERED', 'SHIPPED')` into the `LEFT JOIN orders` `ON` clause, uses `COUNT(DISTINCT o.order_id)`, and wraps `SUM(...)` in `COALESCE(..., 0.00)`.
  - Verified output in `SqlReportsVerifier`: all 5 rows match known answers (PASS).

---

### SQL Report 2: Category Performance and Share of Recognized Revenue

- **Written Requirement:** For every category in `products`, compute
  `units_sold`, `net_revenue` (2 decimals), and `revenue_share_pct` (percentage
  of total recognized revenue across all categories, 2 decimals), including
  unsold categories (`0`, `0.00`, `0.00`), sorted by `net_revenue DESC, category ASC`.
- **Prompt to Copilot:**
  > Write a MySQL report per product category showing units sold, net revenue
  > after order discount, and percentage share of total revenue, keeping
  > categories with zero sales.
- **Known Answers:**
  1. `('Electronics', 4, 8200.00, 60.65)`
  2. `('Home', 3, 3000.00, 22.19)`
  3. `('Books', 3, 2320.00, 17.16)`
  4. `('Furniture', 0, 0.00, 0.00)`
- **Initial Copilot SQL:**
  ```sql
  SELECT p.category,
         SUM(oi.quantity) AS units_sold,
         ROUND(SUM(oi.quantity * oi.unit_price), 2) AS net_revenue
  FROM products AS p
  JOIN order_items AS oi ON oi.product_id = p.product_id
  JOIN orders AS o ON o.order_id = oi.order_id
  WHERE o.status IN ('DELIVERED', 'SHIPPED')
  GROUP BY p.category
  ORDER BY net_revenue DESC, p.category ASC;
  ```
- **Observed Error:**
  - Returned only 3 rows (`Furniture` dropped due to `INNER JOIN`).
  - Omitted `o.discount_percent`, inflating `Electronics` to `8500.00` instead of `8200.00`, `Home` to `3600.00` instead of `3000.00`, and `Books` to `2400.00` instead of `2320.00`.
  - Omitted `revenue_share_pct`.
- **Corrected SQL (`retail_reports.sql` Report 2):**
  Uses a `recognized_lines` CTE (pre-filtering `DELIVERED`/`SHIPPED` orders and applying `discount_percent`), `LEFT JOIN`s it to `products` so `Furniture` stays at `0`, and computes `revenue_share_pct` with a zero-safe `CASE WHEN SUM(net_revenue) OVER () = 0` guard.
  - Verified output in `SqlReportsVerifier`: all 4 categories match known answers (PASS).

---

### SQL Report 3: High-Value Orders Above Average Recognized Order Value

- **Written Requirement:** Return recognized orders (`DELIVERED`, `SHIPPED`)
  whose `net_total` is strictly greater than the overall average recognized order
  value, with columns `order_id`, `customer_name`, `order_date`, `status`,
  `net_total`, sorted by `net_total DESC, order_id ASC`.
- **Prompt to Copilot:**
  > Write a MySQL query listing recognized orders whose net total is greater
  > than the average recognized order total.
- **Known Answers:**
  - Recognized order totals: `O101=3420.00`, `O102=4000.00`, `O104=1800.00`, `O105=2700.00`, `O107=1600.00` -> average = `2704.00`.
  - Orders strictly above `2704.00`:
    1. `('O102', 'Asha Nair', '2026-10-12', 'SHIPPED', 4000.00)`
    2. `('O101', 'Asha Nair', '2026-10-05', 'DELIVERED', 3420.00)`
- **Initial Copilot SQL:**
  ```sql
  SELECT o.order_id, c.customer_name, o.order_date, o.status,
         ROUND(SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0), 2) AS net_total
  FROM orders AS o
  JOIN customers AS c ON c.customer_id = o.customer_id
  JOIN order_items AS oi ON oi.order_id = o.order_id
  WHERE o.status IN ('DELIVERED', 'SHIPPED')
  GROUP BY o.order_id, c.customer_name, o.order_date, o.status
  HAVING SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0)
       > AVG(SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0));
  ```
- **Observed Error:**
  - Failed execution with SQL exception:
    `Invalid use of aggregate function "SUM(((oi.quantity * oi.unit_price) * (100 - o.discount_percent)) / 100.0)" [90054-232]` (SQL forbids nesting `AVG(SUM(...))` in `HAVING`).
- **Corrected SQL (`retail_reports.sql` Report 3):**
  Computes per-order `net_total` in a `recognized_order_totals` CTE and filters in the outer `WHERE` against `(SELECT AVG(net_total) FROM recognized_order_totals)`.
  - Verified output in `SqlReportsVerifier`: `O102 (4000.00)` and `O101 (3420.00)` match known answers (PASS).
