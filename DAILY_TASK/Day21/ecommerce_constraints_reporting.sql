USE ecommerce_reporting;

-- Add data-quality constraints that are not already enforced by the Day 20 schema.
ALTER TABLE customers
    ADD CONSTRAINT chk_customers_name
        CHECK (CHAR_LENGTH(TRIM(customer_name)) >= 2);

ALTER TABLE products
    ADD CONSTRAINT chk_products_name
        CHECK (CHAR_LENGTH(TRIM(product_name)) >= 2);

ALTER TABLE orders
    ADD CONSTRAINT chk_orders_status
        CHECK (status IN ('Processing', 'Shipped', 'Delivered', 'Cancelled')),
    ADD CONSTRAINT chk_orders_date
        CHECK (order_date >= '2020-01-01');

ALTER TABLE order_items
    ADD CONSTRAINT chk_order_items_quantity
        CHECK (quantity BETWEEN 1 AND 1000);

-- Make deletion of a customer cascade through its orders and order items.
ALTER TABLE orders
    DROP FOREIGN KEY fk_orders_customer,
    ADD CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id)
        ON DELETE CASCADE;

ALTER TABLE order_items
    DROP FOREIGN KEY fk_order_items_order,
    ADD CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders (order_id)
        ON DELETE CASCADE;

-- Record rejected statements so every constraint can be demonstrated in one run.
DROP TABLE IF EXISTS constraint_test_results;
CREATE TABLE constraint_test_results (
    test_name VARCHAR(100) PRIMARY KEY,
    rejected BOOLEAN NOT NULL,
    observed_message VARCHAR(255) NOT NULL
);

DROP PROCEDURE IF EXISTS assert_constraint_rejected;
DELIMITER //
CREATE PROCEDURE assert_constraint_rejected(
    IN test_name VARCHAR(100),
    IN statement_text TEXT
)
BEGIN
    DECLARE was_rejected BOOLEAN DEFAULT FALSE;
    DECLARE error_message VARCHAR(255) DEFAULT '';

    DECLARE CONTINUE HANDLER FOR SQLEXCEPTION
    BEGIN
        SET was_rejected = TRUE;
        GET DIAGNOSTICS CONDITION 1
            error_message = MESSAGE_TEXT;
    END;

    SET @constraint_test_sql = statement_text;
    PREPARE constraint_test_statement FROM @constraint_test_sql;
    EXECUTE constraint_test_statement;
    DEALLOCATE PREPARE constraint_test_statement;

    INSERT INTO constraint_test_results
        (test_name, rejected, observed_message)
    VALUES
        (test_name, was_rejected, error_message);
END//
DELIMITER ;

CALL assert_constraint_rejected(
    'customers primary key',
    'INSERT INTO customers VALUES (1, "Duplicate", "duplicate@example.com", "Delhi")'
);
CALL assert_constraint_rejected(
    'customers unique email',
    'INSERT INTO customers VALUES (99, "Duplicate Email", "asha.nair@example.com", "Delhi")'
);
CALL assert_constraint_rejected(
    'customers not null',
    'INSERT INTO customers (customer_id, customer_name, email) VALUES (99, "Missing City", "missing.city@example.com")'
);
CALL assert_constraint_rejected(
    'customers name check',
    'INSERT INTO customers VALUES (99, " ", "blank.name@example.com", "Delhi")'
);
CALL assert_constraint_rejected(
    'products foreign key',
    'INSERT INTO products VALUES (99, "Invalid Category", 999, 1, 100.00, 10)'
);
CALL assert_constraint_rejected(
    'products nonnegative price check',
    'INSERT INTO products VALUES (99, "Invalid Price", 1, 1, -1.00, 10)'
);
CALL assert_constraint_rejected(
    'products name check',
    'INSERT INTO products VALUES (99, " ", 1, 1, 100.00, 10)'
);
CALL assert_constraint_rejected(
    'orders status check',
    'INSERT INTO orders VALUES (999, 1, 4, "2026-05-01", "Unknown")'
);
CALL assert_constraint_rejected(
    'orders date check',
    'INSERT INTO orders VALUES (999, 1, 4, "2019-12-31", "Delivered")'
);
CALL assert_constraint_rejected(
    'order items quantity check',
    'INSERT INTO order_items VALUES (101, 1, 0, 750.00)'
);

SELECT test_name, rejected, observed_message
FROM constraint_test_results
ORDER BY test_name;

SELECT COUNT(*) AS unexpected_constraint_acceptances
FROM constraint_test_results
WHERE rejected = FALSE;

-- The query is intentionally filtered by customer and date before the index is added.
EXPLAIN
SELECT order_id, order_date, status
FROM orders
WHERE customer_id = 1
  AND order_date >= '2026-01-01'
ORDER BY order_date;

CREATE INDEX idx_orders_customer_date
    ON orders (customer_id, order_date);

EXPLAIN
SELECT order_id, order_date, status
FROM orders
WHERE customer_id = 1
  AND order_date >= '2026-01-01'
ORDER BY order_date;

-- A reporting view includes customers with no orders and shows zero revenue.
CREATE OR REPLACE VIEW customer_revenue_report AS
SELECT c.customer_id,
       c.customer_name,
       c.city,
       COUNT(DISTINCT o.order_id) AS order_count,
       COALESCE(
           ROUND(SUM(oi.quantity * oi.unit_price), 2),
           0.00
       ) AS total_revenue
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.customer_id
LEFT JOIN order_items AS oi ON oi.order_id = o.order_id
GROUP BY c.customer_id, c.customer_name, c.city;

SELECT *
FROM customer_revenue_report
ORDER BY total_revenue DESC, customer_name;

-- Delete customer 1 and prove both orders and order items cascade.
START TRANSACTION;

SELECT
    (SELECT COUNT(*) FROM orders WHERE customer_id = 1) AS orders_before,
    (SELECT COUNT(*)
     FROM order_items AS oi
     JOIN orders AS o ON o.order_id = oi.order_id
     WHERE o.customer_id = 1) AS order_items_before;

DELETE FROM customers
WHERE customer_id = 1;

SELECT
    (SELECT COUNT(*) FROM orders WHERE customer_id = 1) AS orders_after,
    (SELECT COUNT(*)
     FROM order_items AS oi
     JOIN orders AS o ON o.order_id = oi.order_id
     WHERE o.customer_id = 1) AS order_items_after;

ROLLBACK;

SELECT
    (SELECT COUNT(*) FROM orders WHERE customer_id = 1) AS orders_after_rollback,
    (SELECT COUNT(*)
     FROM order_items AS oi
     JOIN orders AS o ON o.order_id = oi.order_id
     WHERE o.customer_id = 1) AS order_items_after_rollback;
