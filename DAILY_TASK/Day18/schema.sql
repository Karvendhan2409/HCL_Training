CREATE TABLE faculty (
    faculty_id VARCHAR(10) PRIMARY KEY,
    faculty_name VARCHAR(100) NOT NULL,
    faculty_email VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE students (
    student_id VARCHAR(10) PRIMARY KEY,
    student_name VARCHAR(100) NOT NULL,
    student_email VARCHAR(255) NOT NULL UNIQUE
);

CREATE TABLE courses (
    course_id VARCHAR(10) PRIMARY KEY,
    course_name VARCHAR(150) NOT NULL,
    faculty_id VARCHAR(10) NOT NULL,
    course_fee DECIMAL(10, 2) NOT NULL CHECK (course_fee >= 0),
    CONSTRAINT fk_courses_faculty
        FOREIGN KEY (faculty_id) REFERENCES faculty (faculty_id)
);

CREATE TABLE registrations (
    student_id VARCHAR(10) NOT NULL,
    course_id VARCHAR(10) NOT NULL,
    registration_date DATE NOT NULL,
    CONSTRAINT pk_registrations PRIMARY KEY (student_id, course_id),
    CONSTRAINT fk_registrations_student
        FOREIGN KEY (student_id) REFERENCES students (student_id),
    CONSTRAINT fk_registrations_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
);

INSERT INTO faculty (faculty_id, faculty_name, faculty_email) VALUES
    ('F01', 'Dr. Rao', 'rao@example.edu'),
    ('F02', 'Dr. Iyer', 'iyer@example.edu');

INSERT INTO students (student_id, student_name, student_email) VALUES
    ('S001', 'Ada Chen', 'ada.chen@example.edu'),
    ('S002', 'Ben Ortiz', 'ben.ortiz@example.edu'),
    ('S003', 'Chloe Park', 'chloe.park@example.edu');

INSERT INTO courses (course_id, course_name, faculty_id, course_fee) VALUES
    ('C101', 'Database Foundations', 'F01', 620.00),
    ('C102', 'Java Programming', 'F02', 750.00),
    ('C103', 'Computer Networks', 'F01', 680.00);

INSERT INTO registrations (student_id, course_id, registration_date) VALUES
    ('S001', 'C101', '2026-01-10'),
    ('S001', 'C102', '2026-01-12'),
    ('S002', 'C101', '2026-01-11'),
    ('S002', 'C103', '2026-01-13'),
    ('S003', 'C102', '2026-01-14');
