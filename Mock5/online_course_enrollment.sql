-- Online Course Enrollment and Analytics Management System
-- Target: MySQL 8.0.16+ (CHECK constraints are enforced from 8.0.16).

CREATE TABLE Student (
    student_id INT PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    department VARCHAR(50) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    admission_date DATE NOT NULL
);

CREATE TABLE Course (
    course_id INT PRIMARY KEY,
    course_name VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    course_fee DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_course_fee CHECK (course_fee >= 0)
);

CREATE TABLE Enrollment (
    enrollment_id INT PRIMARY KEY,
    student_id INT NOT NULL,
    course_id INT NOT NULL,
    enrollment_date DATE NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_enrollment_student
        FOREIGN KEY (student_id) REFERENCES Student (student_id),
    CONSTRAINT fk_enrollment_course
        FOREIGN KEY (course_id) REFERENCES Course (course_id),
    CONSTRAINT chk_enrollment_status
        CHECK (status IN ('Enrolled', 'Completed', 'Cancelled'))
);

CREATE TABLE Payment (
    payment_id INT PRIMARY KEY,
    enrollment_id INT NOT NULL UNIQUE,
    amount DECIMAL(10, 2) NOT NULL,
    payment_date DATE NOT NULL,
    payment_status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_payment_enrollment
        FOREIGN KEY (enrollment_id) REFERENCES Enrollment (enrollment_id),
    CONSTRAINT chk_payment_amount CHECK (amount >= 0),
    CONSTRAINT chk_payment_status
        CHECK (payment_status IN ('Pending', 'Successful', 'Failed'))
);

INSERT INTO Student
    (student_id, student_name, department, email, admission_date)
VALUES
    (1001, 'Ananya Rao', 'Computer Science', 'ananya.rao@example.edu', '2024-06-15'),
    (1002, 'Bhavya Nair', 'Information Technology', 'bhavya.nair@example.edu', '2024-06-16'),
    (1003, 'Charan Kumar', 'Computer Science', 'charan.kumar@example.edu', '2024-06-17'),
    (1004, 'Divya Shah', 'Electronics', 'divya.shah@example.edu', '2024-06-18'),
    (1005, 'Eshan Patel', 'Information Technology', 'eshan.patel@example.edu', '2024-06-19'),
    (1006, 'Farah Khan', 'Computer Science', 'farah.khan@example.edu', '2024-06-20'),
    (1007, 'Gokul Menon', 'Mechanical', 'gokul.menon@example.edu', '2024-06-21'),
    (1008, 'Harini Das', 'Electronics', 'harini.das@example.edu', '2024-06-22'),
    (1009, 'Ishaan Roy', 'Information Technology', 'ishaan.roy@example.edu', '2024-06-23'),
    (1010, 'Jaya Singh', 'Civil', 'jaya.singh@example.edu', '2024-06-24');

INSERT INTO Course (course_id, course_name, category, course_fee)
VALUES
    (201, 'SQL Fundamentals', 'Database', 5000.00),
    (202, 'Java Programming', 'Programming', 12000.00),
    (203, 'Data Analytics', 'Analytics', 20000.00),
    (204, 'Cloud Computing', 'Cloud', 24000.00),
    (205, 'UI/UX Design', 'Design', 4500.00);

INSERT INTO Enrollment
    (enrollment_id, student_id, course_id, enrollment_date, status)
VALUES
    (1001, 1001, 201, '2025-01-05', 'Completed'),
    (1002, 1002, 201, '2025-01-06', 'Enrolled'),
    (1003, 1003, 201, '2025-01-07', 'Completed'),
    (1004, 1004, 201, '2025-01-08', 'Enrolled'),
    (1005, 1005, 201, '2025-01-09', 'Enrolled'),
    (1006, 1001, 202, '2025-02-01', 'Enrolled'),
    (1007, 1002, 202, '2025-02-02', 'Enrolled'),
    (1008, 1003, 202, '2025-02-03', 'Enrolled'),
    (1009, 1006, 202, '2025-02-04', 'Enrolled'),
    (1010, 1001, 203, '2025-03-01', 'Enrolled'),
    (1011, 1004, 203, '2025-03-02', 'Enrolled'),
    (1012, 1005, 203, '2025-03-03', 'Enrolled'),
    (1013, 1002, 204, '2025-04-01', 'Enrolled'),
    (1014, 1007, 204, '2025-04-02', 'Enrolled'),
    (1015, 1008, 205, '2025-05-01', 'Enrolled');

INSERT INTO Payment
    (payment_id, enrollment_id, amount, payment_date, payment_status)
VALUES
    (3001, 1001, 5000.00, '2025-01-05', 'Successful'),
    (3002, 1002, 2500.00, '2025-01-06', 'Pending'),
    (3003, 1003, 5000.00, '2025-01-07', 'Successful'),
    (3004, 1004, 5000.00, '2025-01-08', 'Successful'),
    (3005, 1005, 0.00, '2025-01-09', 'Pending'),
    (3006, 1006, 12000.00, '2025-02-01', 'Successful'),
    (3007, 1007, 6000.00, '2025-02-02', 'Pending'),
    (3008, 1008, 12000.00, '2025-02-03', 'Successful'),
    (3009, 1009, 12000.00, '2025-02-04', 'Failed'),
    (3010, 1010, 20000.00, '2025-03-01', 'Successful'),
    (3011, 1011, 10000.00, '2025-03-02', 'Pending'),
    (3012, 1012, 20000.00, '2025-03-03', 'Successful'),
    (3013, 1013, 24000.00, '2025-04-01', 'Successful'),
    (3014, 1014, 24000.00, '2025-04-02', 'Failed'),
    (3015, 1015, 0.00, '2025-05-01', 'Pending');

-- 1. Students in a particular department.
SELECT student_id, student_name, email
FROM Student
WHERE department = 'Computer Science';

-- 2. Courses with fees from Rs. 5,000 through Rs. 20,000 (inclusive).
SELECT course_id, course_name, course_fee
FROM Course
WHERE course_fee BETWEEN 5000 AND 20000;

-- 3. Students enrolled in more than one distinct course.
SELECT s.student_id, s.student_name, COUNT(DISTINCT e.course_id) AS course_count
FROM Student AS s
INNER JOIN Enrollment AS e ON e.student_id = s.student_id
GROUP BY s.student_id, s.student_name
HAVING COUNT(DISTINCT e.course_id) > 1;

-- 4. Every student, including students who have no enrollments.
SELECT s.student_id, s.student_name, e.enrollment_id, c.course_name
FROM Student AS s
LEFT JOIN Enrollment AS e ON e.student_id = s.student_id
LEFT JOIN Course AS c ON c.course_id = e.course_id
ORDER BY s.student_id, e.enrollment_id;

-- 5. Course-wise enrollment count.
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollment_count
FROM Course AS c
LEFT JOIN Enrollment AS e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
ORDER BY c.course_id;

-- 6. Courses with more than three enrollments.
SELECT c.course_id, c.course_name, COUNT(e.enrollment_id) AS enrollment_count
FROM Course AS c
INNER JOIN Enrollment AS e ON e.course_id = c.course_id
GROUP BY c.course_id, c.course_name
HAVING COUNT(e.enrollment_id) > 3;

-- 7. Total revenue from successful payments only.
SELECT COALESCE(SUM(amount), 0.00) AS successful_payment_revenue
FROM Payment
WHERE payment_status = 'Successful';

-- 8. A convenient student, course, enrollment, and payment-status view.
CREATE VIEW StudentCoursePaymentView AS
SELECT s.student_name, c.course_name, e.enrollment_date, p.payment_status
FROM Student AS s
INNER JOIN Enrollment AS e ON e.student_id = s.student_id
INNER JOIN Course AS c ON c.course_id = e.course_id
INNER JOIN Payment AS p ON p.enrollment_id = e.enrollment_id;

SELECT student_name, course_name, enrollment_date, payment_status
FROM StudentCoursePaymentView
ORDER BY student_name, enrollment_date;

-- 9. Index for looking up enrollments by student.
CREATE INDEX idx_enrollment_student_id ON Enrollment (student_id);

-- 10. Enrollments whose payment has not succeeded (pending or failed).
SELECT s.student_id, s.student_name, c.course_name, e.enrollment_id,
       p.amount, p.payment_status
FROM Student AS s
INNER JOIN Enrollment AS e ON e.student_id = s.student_id
INNER JOIN Course AS c ON c.course_id = e.course_id
INNER JOIN Payment AS p ON p.enrollment_id = e.enrollment_id
WHERE p.payment_status <> 'Successful'
ORDER BY s.student_id, e.enrollment_id;

-- Transaction example A: the temporary change is undone by ROLLBACK.
START TRANSACTION;
UPDATE Student
SET department = 'Temporary Department'
WHERE student_id = 1010;
ROLLBACK;

-- Transaction example B: record a confirmed payment and persist it with COMMIT.
START TRANSACTION;
UPDATE Payment
SET payment_status = 'Successful',
    amount = 5000.00
WHERE payment_id = 3005
  AND payment_status = 'Pending';
COMMIT;

-- Optional CRUD examples (run separately; IDs/emails must remain unique):
-- INSERT INTO Student (student_id, student_name, department, email, admission_date)
-- VALUES (1011, 'Kiran Rao', 'Computer Science', 'kiran.rao@example.edu', '2025-06-01');
-- UPDATE Student SET department = 'Data Science' WHERE student_id = 1011;
-- DELETE FROM Student WHERE student_id = 1011;
