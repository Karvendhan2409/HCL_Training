
-- =========================================================
-- ASSIGNMENT 5: SQL AND DATABASE
-- Student Course Management System
-- MySQL 8.x
-- =========================================================

-- TASK 1: DATABASE AND TABLE DESIGN

CREATE DATABASE IF NOT EXISTS student_course_assignment5;

USE student_course_assignment5;

-- Reset tables so the script can be executed again safely.
DROP TABLE IF EXISTS Enrollment;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    department VARCHAR(50) NOT NULL,
    age INT NOT NULL,
    CONSTRAINT chk_student_age CHECK (age >= 16 AND age <= 100)
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL UNIQUE,
    duration_months INT NOT NULL,
    fee DECIMAL(10,2) NOT NULL,
    CONSTRAINT chk_course_duration CHECK (duration_months > 0),
    CONSTRAINT chk_course_fee CHECK (fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    marks DECIMAL(5,2) NOT NULL,
    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id)
        REFERENCES Student(student_id),
    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id)
        REFERENCES Course(course_id),
    CONSTRAINT chk_enrollment_marks CHECK (marks BETWEEN 0 AND 100),
    CONSTRAINT uq_student_course UNIQUE (student_id, course_id)
);

-- Verify table creation.
SHOW TABLES;

DESCRIBE Student;
DESCRIBE Course;
DESCRIBE Enrollment;


-- =========================================================
-- TASK 2: INSERT STUDENT AND COURSE RECORDS
-- =========================================================

INSERT INTO Student
(student_id, student_name, email, department, age)
VALUES
(1001, 'Aarav',   'aarav@gmail.com',   'CSE', 21),
(1002, 'Diya',    'diya@gmail.com',    'ECE', 20),
(1003, 'Kavin',   'kavin@gmail.com',   'CSE', 22),
(1004, 'Meera',   'meera@gmail.com',   'IT',  21),
(1005, 'Rahul',   'rahul@gmail.com',   'ECE', 23),
(1006, 'Sneha',   'sneha@gmail.com',   'IT',  20),
(1007, 'Vikram',  'vikram@gmail.com',  'CSE', 22),
(1008, 'Ananya',  'ananya@gmail.com',  'ECE', 21),
(1009, 'Arjun',   'arjun@gmail.com',   'IT',  23),
(1010, 'Nisha',   'nisha@gmail.com',   'CSE', 20);

INSERT INTO Course
(course_id, course_name, duration_months, fee)
VALUES
(201, 'Java Programming', 3, 5000.00),
(202, 'SQL Database',     2, 3500.00),
(203, 'DBMS',              2, 3000.00),
(204, 'Spring Boot',       4, 6500.00),
(205, 'Web Technology',    3, 4500.00);

-- Verify inserted records.
SELECT * FROM Student;
SELECT * FROM Course;


-- =========================================================
-- TASK 3: SELECT QUERIES
-- WHERE, IN, BETWEEN, LIKE
-- =========================================================

-- 3.1 WHERE: Students belonging to CSE.
SELECT *
FROM Student
WHERE department = 'CSE';

-- 3.2 IN: Students belonging to CSE or ECE.
SELECT *
FROM Student
WHERE department IN ('CSE', 'ECE');

-- 3.3 BETWEEN: Students aged between 20 and 22.
SELECT *
FROM Student
WHERE age BETWEEN 20 AND 22;

-- 3.4 LIKE: Students whose names start with A.
SELECT *
FROM Student
WHERE student_name LIKE 'A%';

-- Additional LIKE example: Names containing 'a'.
SELECT *
FROM Student
WHERE student_name LIKE '%a%';


-- =========================================================
-- TASK 4: INNER JOIN AND LEFT JOIN
-- =========================================================

-- 4.1 INNER JOIN: Display students enrolled in courses.
SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.enrollment_date,
    e.marks
FROM Student s
INNER JOIN Enrollment e
    ON s.student_id = e.student_id
INNER JOIN Course c
    ON e.course_id = c.course_id
ORDER BY s.student_id, c.course_id;

-- 4.2 LEFT JOIN: Display all students,
-- including students who are not enrolled in any course.
SELECT
    s.student_id,
    s.student_name,
    c.course_name,
    e.marks
FROM Student s
LEFT JOIN Enrollment e
    ON s.student_id = e.student_id
LEFT JOIN Course c
    ON e.course_id = c.course_id
ORDER BY s.student_id;


-- =========================================================
-- TASK 5: GROUP BY, HAVING, COUNT, AVG
-- COURSE-WISE REPORT
-- =========================================================

SELECT
    c.course_id,
    c.course_name,
    COUNT(e.enrollment_id) AS total_students,
    ROUND(AVG(e.marks), 2) AS average_marks
FROM Course c
INNER JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) >= 2
ORDER BY average_marks DESC;


-- Additional report: Include courses with zero enrollments.
SELECT
    c.course_name,
    COUNT(e.enrollment_id) AS total_students,
    ROUND(AVG(e.marks), 2) AS average_marks
FROM Course c
LEFT JOIN Enrollment e
    ON c.course_id = e.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;


-- =========================================================
-- ENROLLMENT DATA FOR JOIN AND AGGREGATE QUERIES
-- =========================================================

INSERT INTO Enrollment
(enrollment_id, student_id, course_id, enrollment_date, marks)
VALUES
(1,  1001, 201, '2026-01-10', 88.00),
(2,  1002, 201, '2026-01-11', 76.00),
(3,  1003, 201, '2026-01-12', 91.00),
(4,  1004, 201, '2026-01-13', 45.00),
(5,  1005, 201, '2026-01-14', 82.00),
(6,  1001, 202, '2026-02-01', 90.00),
(7,  1003, 202, '2026-02-02', 80.00),
(8,  1006, 202, '2026-02-03', 72.00),
(9,  1007, 202, '2026-02-04', 65.00),
(10, 1002, 203, '2026-02-10', 85.00),
(11, 1005, 203, '2026-02-11', 79.00),
(12, 1008, 203, '2026-02-12', 92.00),
(13, 1001, 204, '2026-03-01', 78.00),
(14, 1009, 204, '2026-03-02', 88.00),
(15, 1009, 205, '2026-03-05', 74.00);

-- Verify enrollment data.
SELECT * FROM Enrollment;


-- =========================================================
-- TASK 6: TRANSACTION - COMMIT AND ROLLBACK
-- Use a separate test database.
-- =========================================================

CREATE DATABASE IF NOT EXISTS transaction_test_db;

USE transaction_test_db;

DROP TABLE IF EXISTS transaction_demo;

CREATE TABLE transaction_demo (
    transaction_id INT PRIMARY KEY,
    description VARCHAR(100) NOT NULL,
    amount DECIMAL(10,2) NOT NULL
);

-- 6.1 ROLLBACK demonstration.
START TRANSACTION;

INSERT INTO transaction_demo
(transaction_id, description, amount)
VALUES
(1, 'Temporary transaction - rollback', 1000.00);

SELECT * FROM transaction_demo;

ROLLBACK;

-- The inserted record should no longer exist.
SELECT * FROM transaction_demo;

-- 6.2 COMMIT demonstration.
START TRANSACTION;

INSERT INTO transaction_demo
(transaction_id, description, amount)
VALUES
(2, 'Permanent transaction - commit', 2000.00);

COMMIT;

-- The committed record should remain in the table.
SELECT * FROM transaction_demo;

-- Return to the assignment database.
USE student_course_assignment5;

-- Final verification.
SELECT COUNT(*) AS total_students FROM Student;
SELECT COUNT(*) AS total_courses FROM Course;
SELECT COUNT(*) AS total_enrollments FROM Enrollment;

-- END OF ASSIGNMENT 5
