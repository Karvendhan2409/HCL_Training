DROP DATABASE IF EXISTS ecommerce_reporting;
CREATE DATABASE ecommerce_reporting;
USE ecommerce_reporting;

CREATE TABLE customers (
    customer_id INT PRIMARY KEY,
    customer_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    city VARCHAR(50) NOT NULL
);

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    manager_id INT NULL,
    job_title VARCHAR(50) NOT NULL,
    CONSTRAINT fk_employees_manager
        FOREIGN KEY (manager_id) REFERENCES employees (employee_id)
);

CREATE TABLE suppliers (
    supplier_id INT PRIMARY KEY,
    supplier_name VARCHAR(100) NOT NULL,
    country VARCHAR(50) NOT NULL
);

CREATE TABLE categories (
    category_id INT PRIMARY KEY,
    category_name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE products (
    product_id INT PRIMARY KEY,
    product_name VARCHAR(100) NOT NULL,
    category_id INT NOT NULL,
    supplier_id INT NOT NULL,
    unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0),
    units_in_stock INT NOT NULL CHECK (units_in_stock >= 0),
    CONSTRAINT fk_products_category
        FOREIGN KEY (category_id) REFERENCES categories (category_id),
    CONSTRAINT fk_products_supplier
        FOREIGN KEY (supplier_id) REFERENCES suppliers (supplier_id)
);

CREATE TABLE orders (
    order_id INT PRIMARY KEY,
    customer_id INT NOT NULL,
    employee_id INT NOT NULL,
    order_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_orders_customer
        FOREIGN KEY (customer_id) REFERENCES customers (customer_id),
    CONSTRAINT fk_orders_employee
        FOREIGN KEY (employee_id) REFERENCES employees (employee_id)
);

CREATE TABLE order_items (
    order_id INT NOT NULL,
    product_id INT NOT NULL,
    quantity INT NOT NULL CHECK (quantity > 0),
    unit_price DECIMAL(10, 2) NOT NULL CHECK (unit_price >= 0),
    CONSTRAINT pk_order_items PRIMARY KEY (order_id, product_id),
    CONSTRAINT fk_order_items_order
        FOREIGN KEY (order_id) REFERENCES orders (order_id),
    CONSTRAINT fk_order_items_product
        FOREIGN KEY (product_id) REFERENCES products (product_id)
);

INSERT INTO customers (customer_id, customer_name, email, city) VALUES
    (1, 'Asha Nair', 'asha.nair@example.com', 'Bengaluru'),
    (2, 'Ravi Kumar', 'ravi.kumar@example.com', 'Chennai'),
    (3, 'Meera Shah', 'meera.shah@example.com', 'Mumbai'),
    (4, 'Nitin Rao', 'nitin.rao@example.com', 'Hyderabad'),
    (5, 'Leena Das', 'leena.das@example.com', 'Pune'),
    (6, 'Kabir Singh', 'kabir.singh@example.com', 'Delhi');

INSERT INTO employees (employee_id, employee_name, manager_id, job_title) VALUES
    (1, 'Priya Kapoor', NULL, 'Director'),
    (2, 'Arjun Menon', 1, 'Sales Manager'),
    (3, 'Sneha Reddy', 1, 'Operations Manager'),
    (4, 'Vikram Iyer', 2, 'Sales Executive'),
    (5, 'Neha Joshi', 2, 'Sales Executive'),
    (6, 'Karan Bose', 3, 'Fulfillment Executive');

INSERT INTO suppliers (supplier_id, supplier_name, country) VALUES
    (1, 'Northstar Goods', 'India'),
    (2, 'Brightline Imports', 'Singapore'),
    (3, 'Greenfield Traders', 'India'),
    (4, 'Apex Wholesale', 'Japan');

INSERT INTO categories (category_id, category_name) VALUES
    (1, 'Electronics'),
    (2, 'Books'),
    (3, 'Home & Kitchen'),
    (4, 'Sports');

INSERT INTO products
    (product_id, product_name, category_id, supplier_id, unit_price, units_in_stock)
VALUES
    (1, 'Wireless Mouse', 1, 1, 750.00, 45),
    (2, 'Bluetooth Speaker', 1, 2, 2400.00, 20),
    (3, 'Data Structures Handbook', 2, 3, 900.00, 35),
    (4, 'SQL Essentials', 2, 1, 650.00, 50),
    (5, 'Electric Kettle', 3, 2, 1800.00, 18),
    (6, 'Cookware Set', 3, 3, 3200.00, 12),
    (7, 'Yoga Mat', 4, 4, 1200.00, 30),
    (8, 'Running Shoes', 4, 4, 3600.00, 16);

INSERT INTO orders (order_id, customer_id, employee_id, order_date, status) VALUES
    (101, 1, 4, '2026-01-05', 'Delivered'),
    (102, 2, 5, '2026-01-10', 'Delivered'),
    (103, 1, 4, '2026-02-03', 'Shipped'),
    (104, 3, 5, '2026-02-14', 'Delivered'),
    (105, 4, 4, '2026-03-01', 'Processing'),
    (106, 2, 5, '2026-03-12', 'Delivered'),
    (107, 5, 4, '2026-04-08', 'Cancelled'),
    (108, 1, 5, '2026-04-20', 'Delivered');

INSERT INTO order_items (order_id, product_id, quantity, unit_price) VALUES
    (101, 1, 2, 750.00),
    (101, 4, 1, 650.00),
    (102, 2, 1, 2400.00),
    (102, 7, 2, 1200.00),
    (103, 5, 1, 1800.00),
    (103, 3, 2, 900.00),
    (104, 6, 1, 3200.00),
    (104, 8, 1, 3600.00),
    (105, 1, 3, 750.00),
    (105, 4, 2, 650.00),
    (106, 2, 2, 2400.00),
    (106, 7, 1, 1200.00),
    (107, 5, 1, 1800.00),
    (108, 8, 1, 3600.00),
    (108, 3, 1, 900.00);

-- 1. Customers who have never placed an order.
SELECT c.customer_id, c.customer_name, c.email
FROM customers AS c
LEFT JOIN orders AS o ON o.customer_id = c.customer_id
WHERE o.order_id IS NULL
ORDER BY c.customer_name;

-- 2. Revenue by category.
SELECT c.category_name,
       ROUND(SUM(oi.quantity * oi.unit_price), 2) AS revenue
FROM categories AS c
JOIN products AS p ON p.category_id = c.category_id
JOIN order_items AS oi ON oi.product_id = p.product_id
GROUP BY c.category_id, c.category_name
ORDER BY revenue DESC;

-- 3. Categories whose average order value exceeds 3,000.
SELECT c.category_name,
       ROUND(AVG(category_order.order_value), 2) AS average_order_value
FROM (
    SELECT o.order_id,
           p.category_id,
           SUM(oi.quantity * oi.unit_price) AS order_value
    FROM orders AS o
    JOIN order_items AS oi ON oi.order_id = o.order_id
    JOIN products AS p ON p.product_id = oi.product_id
    GROUP BY o.order_id, p.category_id
) AS category_order
JOIN categories AS c ON c.category_id = category_order.category_id
GROUP BY c.category_id, c.category_name
HAVING AVG(category_order.order_value) > 3000
ORDER BY average_order_value DESC;

-- 4. Employee-manager pairs.
SELECT e.employee_name AS employee,
       m.employee_name AS manager,
       e.job_title
FROM employees AS e
JOIN employees AS m ON m.employee_id = e.manager_id
ORDER BY manager, employee;

-- 5. Complete list of product names and supplier names.
SELECT product_name AS entity_name, 'Product' AS entity_type
FROM products
UNION
SELECT supplier_name AS entity_name, 'Supplier' AS entity_type
FROM suppliers
ORDER BY entity_type, entity_name;

-- 6. Customers ranked by total revenue.
SELECT c.customer_name,
       COUNT(DISTINCT o.order_id) AS order_count,
       ROUND(SUM(oi.quantity * oi.unit_price), 2) AS total_revenue
FROM customers AS c
JOIN orders AS o ON o.customer_id = c.customer_id
JOIN order_items AS oi ON oi.order_id = o.order_id
GROUP BY c.customer_id, c.customer_name
ORDER BY total_revenue DESC, c.customer_name;

-- 7. Monthly revenue for 2026.
SELECT DATE_FORMAT(o.order_date, '%Y-%m') AS sales_month,
       ROUND(SUM(oi.quantity * oi.unit_price), 2) AS monthly_revenue
FROM orders AS o
JOIN order_items AS oi ON oi.order_id = o.order_id
WHERE o.order_date >= '2026-01-01'
  AND o.order_date < '2027-01-01'
GROUP BY DATE_FORMAT(o.order_date, '%Y-%m')
ORDER BY sales_month;

-- 8. Five best-selling products by quantity.
SELECT p.product_name,
       SUM(oi.quantity) AS units_sold,
       ROUND(SUM(oi.quantity * oi.unit_price), 2) AS revenue
FROM products AS p
JOIN order_items AS oi ON oi.product_id = p.product_id
GROUP BY p.product_id, p.product_name
ORDER BY units_sold DESC, revenue DESC
LIMIT 5;

-- 9. Order counts by status.
SELECT status, COUNT(*) AS order_count
FROM orders
GROUP BY status
ORDER BY order_count DESC, status;

-- 10. Products with low stock and their supplier details.
SELECT p.product_name,
       p.units_in_stock,
       s.supplier_name,
       s.country
FROM products AS p
JOIN suppliers AS s ON s.supplier_id = p.supplier_id
WHERE p.units_in_stock < 20
ORDER BY p.units_in_stock, p.product_name;
