DROP DATABASE IF EXISTS employee_directory;
CREATE DATABASE employee_directory;
USE employee_directory;

CREATE TABLE departments (
    department_id INT PRIMARY KEY,
    department_name VARCHAR(50) NOT NULL UNIQUE,
    location VARCHAR(50) NOT NULL
);

CREATE TABLE employees (
    employee_id INT PRIMARY KEY,
    employee_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    department_id INT NOT NULL,
    salary DECIMAL(10, 2) NOT NULL CHECK (salary >= 0),
    hire_date DATE NOT NULL,
    CONSTRAINT fk_employees_department
        FOREIGN KEY (department_id) REFERENCES departments (department_id)
);

INSERT INTO departments (department_id, department_name, location) VALUES
    (10, 'Engineering', 'Bengaluru'),
    (20, 'Human Resources', 'Chennai'),
    (30, 'Finance', 'Mumbai'),
    (40, 'Marketing', 'Pune'),
    (50, 'Sales', 'Hyderabad'),
    (60, 'Support', 'Delhi');

INSERT INTO employees
    (employee_id, employee_name, email, department_id, salary, hire_date)
VALUES
    (1, 'Aarav Sharma', 'aarav.sharma@example.com', 10, 92000.00, '2021-03-15'),
    (2, 'Ananya Rao', 'ananya.rao@example.com', 20, 68000.00, '2022-07-01'),
    (3, 'Bhavesh Singh', 'bhavesh.singh@example.com', 30, 78000.00, '2020-11-20'),
    (4, 'Chloe D''Souza', 'chloe.dsouza@example.com', 40, 71000.00, '2023-01-10'),
    (5, 'David Kumar', 'david.kumar@example.com', 50, 64000.00, '2021-09-05'),
    (6, 'Diya Patel', 'diya.patel@example.com', 10, 105000.00, '2019-06-18'),
    (7, 'Ethan Nair', 'ethan.nair@example.com', 60, 52000.00, '2024-02-12'),
    (8, 'Farah Khan', 'farah.khan@example.com', 30, 89000.00, '2020-08-24'),
    (9, 'Gaurav Mehta', 'gaurav.mehta@example.com', 50, 73000.00, '2022-04-19'),
    (10, 'Hannah George', 'hannah.george@example.com', 20, 62000.00, '2023-05-30'),
    (11, 'Ishaan Verma', 'ishaan.verma@example.com', 10, 115000.00, '2018-10-08'),
    (12, 'Jaya Reddy', 'jaya.reddy@example.com', 40, 76000.00, '2021-12-14'),
    (13, 'Kabir Joshi', 'kabir.joshi@example.com', 60, 48000.00, '2024-06-03'),
    (14, 'Kavya Iyer', 'kavya.iyer@example.com', 30, 82500.00, '2022-02-21'),
    (15, 'Laksh Menon', 'laksh.menon@example.com', 50, 69000.00, '2023-03-11'),
    (16, 'Leena Thomas', 'leena.thomas@example.com', 20, 75000.00, '2020-07-17'),
    (17, 'Manav Gupta', 'manav.gupta@example.com', 10, 98000.00, '2021-01-25'),
    (18, 'Mira Das', 'mira.das@example.com', 40, 67000.00, '2022-09-09'),
    (19, 'Nikhil Bhat', 'nikhil.bhat@example.com', 60, 56000.00, '2023-08-16'),
    (20, 'Neha Jain', 'neha.jain@example.com', 30, 94000.00, '2019-12-02'),
    (21, 'Om Prakash', 'om.prakash@example.com', 50, 72000.00, '2021-04-28'),
    (22, 'Priya Kapoor', 'priya.kapoor@example.com', 10, 108000.00, '2019-08-13'),
    (23, 'Rohan Pillai', 'rohan.pillai@example.com', 20, 59000.00, '2024-01-22'),
    (24, 'Riya Sen', 'riya.sen@example.com', 40, 81000.00, '2020-05-07'),
    (25, 'Sana Ali', 'sana.ali@example.com', 60, 61000.00, '2022-06-26'),
    (26, 'Tanvi Shah', 'tanvi.shah@example.com', 30, 87000.00, '2021-10-04'),
    (27, 'Uday Malhotra', 'uday.malhotra@example.com', 50, 66000.00, '2023-09-18'),
    (28, 'Varun Bose', 'varun.bose@example.com', 10, 102000.00, '2020-02-29'),
    (29, 'Yash Arora', 'yash.arora@example.com', 20, 70000.00, '2022-11-15'),
    (30, 'Zara Fernandes', 'zara.fernandes@example.com', 60, 54000.00, '2024-04-08');

-- 1. Employees with salaries from 70,000 to 90,000, inclusive.
SELECT employee_id, employee_name, salary
FROM employees
WHERE salary BETWEEN 70000 AND 90000
ORDER BY salary;

-- 2. Employees whose names begin with "A".
SELECT employee_id, employee_name
FROM employees
WHERE employee_name LIKE 'A%'
ORDER BY employee_name;

-- 3. Employees in Engineering, Finance, or Sales.
SELECT e.employee_id, e.employee_name, d.department_name
FROM employees AS e
JOIN departments AS d ON d.department_id = e.department_id
WHERE d.department_name IN ('Engineering', 'Finance', 'Sales')
ORDER BY d.department_name, e.employee_name;

-- 4. Employees earning more than 80,000, sorted by salary descending.
SELECT employee_id, employee_name, salary
FROM employees
WHERE salary > 80000
ORDER BY salary DESC;

-- 5. Employees hired in 2022 or later, sorted by hire date.
SELECT employee_id, employee_name, hire_date
FROM employees
WHERE hire_date >= '2022-01-01'
ORDER BY hire_date;

-- 6. Employees whose names contain "a" (case-insensitive in the default collation).
SELECT employee_id, employee_name
FROM employees
WHERE employee_name LIKE '%a%'
ORDER BY employee_name;

-- 7. Employees in departments 10 and 20 with salaries below 75,000.
SELECT employee_id, employee_name, department_id, salary
FROM employees
WHERE department_id IN (10, 20)
  AND salary < 75000
ORDER BY salary DESC;

-- 8. Employees hired before 2021, sorted by name.
SELECT employee_id, employee_name, hire_date
FROM employees
WHERE hire_date < '2021-01-01'
ORDER BY employee_name;

-- 9. Employees whose names end with "a", sorted by department and name.
SELECT employee_id, employee_name, department_id
FROM employees
WHERE employee_name LIKE '%a'
ORDER BY department_id, employee_name;

-- 10. Departments with employees earning at least 100,000.
SELECT DISTINCT d.department_id, d.department_name
FROM departments AS d
JOIN employees AS e ON e.department_id = d.department_id
WHERE e.salary >= 100000
ORDER BY d.department_name;

-- 11. The five highest-paid employees.
SELECT employee_id, employee_name, salary
FROM employees
ORDER BY salary DESC, employee_name
LIMIT 5;

-- 12. Employee count and average salary by department, sorted by average salary.
SELECT d.department_name,
       COUNT(e.employee_id) AS employee_count,
       ROUND(AVG(e.salary), 2) AS average_salary
FROM departments AS d
LEFT JOIN employees AS e ON e.department_id = d.department_id
GROUP BY d.department_id, d.department_name
ORDER BY average_salary DESC;

-- Safe update practice: use the primary key in WHERE, inspect the row,
-- update inside a transaction, and roll back the demonstration change.
START TRANSACTION;

SELECT employee_id, employee_name, salary
FROM employees
WHERE employee_id = 1;

UPDATE employees
SET salary = salary + 500
WHERE employee_id = 1;

SELECT employee_id, employee_name, salary
FROM employees
WHERE employee_id = 1;

ROLLBACK;

SELECT employee_id, employee_name, salary
FROM employees
WHERE employee_id = 1;
