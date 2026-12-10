# Mock 5 - Online Course Enrollment and Analytics Management System

This solution uses MySQL 8.0.16 or later. Run
[online_course_enrollment.sql](./online_course_enrollment.sql) in a new database.
The script creates the four tables, inserts 10 students, 5 courses, 15
enrollments, and one payment per enrollment, then demonstrates the requested
queries, view, index, and transactions.

## Design notes

- Primary keys identify rows; foreign keys enforce the student-course-enrollment-payment relationships.
- Student email is unique. An enrollment can have at most one payment record in this sample design.
- `CHECK` constraints reject negative fees/amounts and unsupported enrollment/payment statuses.
- `StudentCoursePaymentView` shows student name, course name, enrollment date, and payment status.
- `idx_enrollment_student_id` supports searches and joins that look up enrollments by student.
- The rollback example leaves its temporary department change unapplied. The commit example marks payment `3005` successful and records its full fee.
- The successful-payment revenue query runs before the transaction examples, so its initial total is **Rs. 103,000.00**.

The script includes examples for all 13 task requirements. The final commented
section shows optional insert, update, and delete statements without changing
the seeded record counts.
