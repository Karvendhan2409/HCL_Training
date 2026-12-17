DROP DATABASE IF EXISTS retail_analytics_lab;
CREATE DATABASE retail_analytics_lab;
USE retail_analytics_lab;

CREATE TABLE customers (
    customer_id VARCHAR(10) PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    city VARCHAR(50) NOT NULL,
    tier VARCHAR(20) NOT NULL
);

CREATE TABLE products (
    product_id VARCHAR(10) PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0)
);

CREATE TABLE orders (
    order_id VARCHAR(10) PRIMARY KEY,
    customer_id VARCHAR(10) NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    discount_percent INT NOT NULL DEFAULT 0 CHECK (discount_percent BETWEEN 0 AND 100),
    CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
);

CREATE TABLE order_items (
    order_id VARCHAR(10) NOT NULL,
    product_id VARCHAR(10) NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0),
    CONSTRAINT pk_order_items PRIMARY KEY (order_id, product_id),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products (product_id)
);

INSERT INTO customers (customer_id, customer_name, city, tier) VALUES
    ('C1', 'Asha Nair', 'Bengaluru', 'GOLD'),
    ('C2', 'Ravi Kumar', 'Chennai', 'SILVER'),
    ('C3', 'Meera Shah', 'Mumbai', 'GOLD'),
    ('C4', 'Nitin Rao', 'Hyderabad', 'BRONZE'),
    ('C5', 'Leena Das', 'Pune', 'SILVER');

INSERT INTO products (product_id, product_name, category, unit_price) VALUES
    ('P1', 'Laptop Stand', 'Electronics', 1500.00),
    ('P2', 'Mechanical Keyboard', 'Electronics', 4000.00),
    ('P3', 'Clean Code Book', 'Books', 800.00),
    ('P4', 'Desk Lamp', 'Home', 1200.00),
    ('P5', 'Ergonomic Chair', 'Furniture', 9500.00);

INSERT INTO orders (order_id, customer_id, order_date, status, discount_percent) VALUES
    ('O101', 'C1', '2026-10-05', 'DELIVERED', 10),
    ('O102', 'C1', '2026-10-12', 'SHIPPED', 0),
    ('O103', 'C2', '2026-10-18', 'CANCELLED', 0),
    ('O104', 'C2', '2026-11-02', 'DELIVERED', 25),
    ('O105', 'C3', '2026-11-10', 'DELIVERED', 0),
    ('O106', 'C3', '2026-11-20', 'RETURNED', 0),
    ('O107', 'C4', '2026-11-25', 'DELIVERED', 0);

INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
    ('O101', 'P1', 2, 1500.00),
    ('O101', 'P3', 1, 800.00),
    ('O102', 'P2', 1, 4000.00),
    ('O103', 'P2', 2, 4000.00),
    ('O104', 'P4', 2, 1200.00),
    ('O105', 'P1', 1, 1500.00),
    ('O105', 'P4', 1, 1200.00),
    ('O106', 'P3', 3, 800.00),
    ('O107', 'P3', 2, 800.00);

-- Report 1 (Corrected): Customer lifetime recognized spend and order count,
-- including customers with zero recognized orders.
SELECT c.customer_id,
       c.customer_name,
       c.tier,
       COUNT(DISTINCT o.order_id) AS recognized_orders,
       ROUND(
           COALESCE(
               SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0),
               0.00
           ),
           2
       ) AS total_net_spend
FROM customers AS c
LEFT JOIN orders AS o
       ON o.customer_id = c.customer_id
      AND o.status IN ('DELIVERED', 'SHIPPED')
LEFT JOIN order_items AS oi
       ON oi.order_id = o.order_id
GROUP BY c.customer_id, c.customer_name, c.tier
ORDER BY total_net_spend DESC, c.customer_name ASC;

-- Report 2 (Corrected): Category performance and share of recognized revenue,
-- including categories with zero recognized sales.
WITH recognized_lines AS (
    SELECT oi.product_id,
           oi.quantity,
           oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0 AS line_net
    FROM orders AS o
    JOIN order_items AS oi ON oi.order_id = o.order_id
    WHERE o.status IN ('DELIVERED', 'SHIPPED')
),
category_totals AS (
    SELECT p.category,
           COALESCE(SUM(rl.quantity), 0) AS units_sold,
           ROUND(COALESCE(SUM(rl.line_net), 0.00), 2) AS net_revenue
    FROM products AS p
    LEFT JOIN recognized_lines AS rl ON rl.product_id = p.product_id
    GROUP BY p.category
)
SELECT category,
       units_sold,
       net_revenue,
       ROUND(
           CASE
               WHEN SUM(net_revenue) OVER () = 0 THEN 0.00
               ELSE net_revenue * 100.0 / SUM(net_revenue) OVER ()
           END,
           2
       ) AS revenue_share_pct
FROM category_totals
ORDER BY net_revenue DESC, category ASC;

-- Report 3 (Corrected): Recognized orders whose net total exceeds the overall
-- average recognized order value.
WITH recognized_order_totals AS (
    SELECT o.order_id,
           c.customer_name,
           o.order_date,
           o.status,
           ROUND(
               SUM(oi.quantity * oi.unit_price * (100 - o.discount_percent) / 100.0),
               2
           ) AS net_total
    FROM orders AS o
    JOIN customers AS c ON c.customer_id = o.customer_id
    JOIN order_items AS oi ON oi.order_id = o.order_id
    WHERE o.status IN ('DELIVERED', 'SHIPPED')
    GROUP BY o.order_id, c.customer_name, o.order_date, o.status
)
SELECT order_id,
       customer_name,
       order_date,
       status,
       net_total
FROM recognized_order_totals
WHERE net_total > (SELECT AVG(net_total) FROM recognized_order_totals)
ORDER BY net_total DESC, order_id ASC;
