-- Day 24 - A2 SQL Practical: NGO Donation & Volunteer Management
-- Target: MySQL 8.4 (matches PROJECT Flyway schema V1 + V3)

DROP DATABASE IF EXISTS ngo_a2_practical;
CREATE DATABASE ngo_a2_practical;
USE ngo_a2_practical;

-- ============================================================================
-- 1. SCHEMA (Exact NGO Project Tables, Constraints, and Indexes from V1 + V3)
-- ============================================================================

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email),
    CONSTRAINT chk_users_role CHECK (role IN ('ADMIN', 'DONOR', 'VOLUNTEER', 'NGO_COORDINATOR'))
);

CREATE TABLE volunteer_profiles (
    id BIGINT NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    skills_summary VARCHAR(500),
    interests VARCHAR(500),
    availability VARCHAR(500),
    approval_status VARCHAR(30) NOT NULL,
    approved_at TIMESTAMP(6),
    approved_by BIGINT,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_volunteer_profiles_user UNIQUE (user_id),
    CONSTRAINT fk_volunteer_profiles_user FOREIGN KEY (user_id) REFERENCES users (id),
    CONSTRAINT fk_volunteer_profiles_approver FOREIGN KEY (approved_by) REFERENCES users (id),
    CONSTRAINT chk_volunteer_approval_status CHECK (
        approval_status IN ('PENDING', 'APPROVED', 'REJECTED')
    )
);

CREATE TABLE skills (
    id BIGINT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_skills_name UNIQUE (name)
);

CREATE TABLE volunteer_skills (
    volunteer_profile_id BIGINT NOT NULL,
    skill_id BIGINT NOT NULL,
    PRIMARY KEY (volunteer_profile_id, skill_id),
    CONSTRAINT fk_volunteer_skills_profile FOREIGN KEY (volunteer_profile_id)
        REFERENCES volunteer_profiles (id) ON DELETE CASCADE,
    CONSTRAINT fk_volunteer_skills_skill FOREIGN KEY (skill_id)
        REFERENCES skills (id) ON DELETE CASCADE
);

CREATE TABLE campaigns (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    target_amount DECIMAL(12, 2) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_by BIGINT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_campaigns_created_by FOREIGN KEY (created_by) REFERENCES users (id),
    CONSTRAINT chk_campaign_target_amount CHECK (target_amount > 0),
    CONSTRAINT chk_campaign_dates CHECK (end_date >= start_date),
    CONSTRAINT chk_campaign_status CHECK (
        status IN ('DRAFT', 'ACTIVE', 'PAUSED', 'COMPLETED', 'CANCELLED')
    )
);

CREATE TABLE donations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    donor_id BIGINT NOT NULL,
    campaign_id BIGINT,
    amount DECIMAL(12, 2) NOT NULL,
    status VARCHAR(30) NOT NULL,
    donated_at TIMESTAMP(6) NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_donations_donor FOREIGN KEY (donor_id) REFERENCES users (id),
    CONSTRAINT fk_donations_campaign FOREIGN KEY (campaign_id) REFERENCES campaigns (id),
    CONSTRAINT chk_donation_amount CHECK (amount > 0),
    CONSTRAINT chk_donation_status CHECK (
        status IN ('PENDING', 'CONFIRMED', 'REFUND_REQUESTED', 'REFUNDED', 'CANCELLED')
    )
);

CREATE TABLE events (
    id BIGINT NOT NULL AUTO_INCREMENT,
    title VARCHAR(150) NOT NULL,
    description VARCHAR(2000),
    location VARCHAR(255) NOT NULL,
    event_date TIMESTAMP(6) NOT NULL,
    capacity INT NOT NULL,
    status VARCHAR(30) NOT NULL,
    coordinator_id BIGINT NOT NULL,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_events_coordinator FOREIGN KEY (coordinator_id) REFERENCES users (id),
    CONSTRAINT chk_event_capacity CHECK (capacity > 0),
    CONSTRAINT chk_event_status CHECK (
        status IN ('DRAFT', 'OPEN', 'FULL', 'CANCELLED', 'COMPLETED')
    )
);

CREATE TABLE event_registrations (
    id BIGINT NOT NULL AUTO_INCREMENT,
    event_id BIGINT NOT NULL,
    volunteer_profile_id BIGINT NOT NULL,
    registration_status VARCHAR(30) NOT NULL,
    attendance VARCHAR(30) NOT NULL,
    registered_at TIMESTAMP(6) NOT NULL,
    reviewed_at TIMESTAMP(6),
    reviewed_by BIGINT,
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT uk_event_registration UNIQUE (event_id, volunteer_profile_id),
    CONSTRAINT fk_event_registrations_event FOREIGN KEY (event_id) REFERENCES events (id),
    CONSTRAINT fk_event_registrations_volunteer FOREIGN KEY (volunteer_profile_id)
        REFERENCES volunteer_profiles (id),
    CONSTRAINT fk_event_registrations_reviewer FOREIGN KEY (reviewed_by) REFERENCES users (id),
    CONSTRAINT chk_registration_status CHECK (
        registration_status IN ('PENDING', 'APPROVED', 'REJECTED', 'CANCELLED')
    ),
    CONSTRAINT chk_attendance CHECK (
        attendance IN ('NOT_RECORDED', 'PRESENT', 'ABSENT')
    )
);

CREATE TABLE notifications (
    id BIGINT NOT NULL AUTO_INCREMENT,
    recipient_id BIGINT NOT NULL,
    title VARCHAR(150) NOT NULL,
    message VARCHAR(1000) NOT NULL,
    type VARCHAR(30) NOT NULL,
    read_at TIMESTAMP(6),
    created_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    updated_at TIMESTAMP(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6),
    PRIMARY KEY (id),
    CONSTRAINT fk_notifications_recipient FOREIGN KEY (recipient_id)
        REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT chk_notification_type CHECK (
        type IN ('DONATION', 'VOLUNTEER', 'EVENT', 'CAMPAIGN', 'SYSTEM')
    )
);

CREATE INDEX idx_donations_donor ON donations (donor_id);
CREATE INDEX idx_donations_donated_at ON donations (donated_at);
CREATE INDEX idx_donations_donor_donated_at ON donations (donor_id, donated_at);
CREATE INDEX idx_events_event_date ON events (event_date);
CREATE INDEX idx_event_registrations_event ON event_registrations (event_id);
CREATE INDEX idx_event_registrations_volunteer ON event_registrations (volunteer_profile_id);
CREATE INDEX idx_campaigns_status_dates ON campaigns (status, start_date, end_date);
CREATE INDEX idx_notifications_recipient_created ON notifications (recipient_id, created_at);

-- ============================================================================
-- 2. SEED DATA (12 users, 4 volunteer profiles, 4 skills, 4 campaigns,
--               9 donations, 4 events, 6 event registrations, 6 notifications)
-- ============================================================================

INSERT INTO users (id, name, email, password_hash, role) VALUES
    (1, 'System Administrator', 'admin@ngo.local', '$2a$10$hash', 'ADMIN'),
    (2, 'Community Coordinator', 'coordinator@ngo.local', '$2a$10$hash', 'NGO_COORDINATOR'),
    (3, 'Priya Nair', 'priya.coord@ngo.local', '$2a$10$hash', 'NGO_COORDINATOR'),
    (4, 'Jordan Donor', 'donor@ngo.local', '$2a$10$hash', 'DONOR'),
    (5, 'Ananya Rao', 'ananya.donor@ngo.local', '$2a$10$hash', 'DONOR'),
    (6, 'Vikram Mehta', 'vikram.donor@ngo.local', '$2a$10$hash', 'DONOR'),
    (7, 'Taylor Volunteer', 'volunteer@ngo.local', '$2a$10$hash', 'VOLUNTEER'),
    (8, 'Kiran Verma', 'kiran.vol@ngo.local', '$2a$10$hash', 'VOLUNTEER'),
    (9, 'Meera Iyer', 'meera.vol@ngo.local', '$2a$10$hash', 'VOLUNTEER'),
    (10, 'Rohan Das', 'rohan.vol@ngo.local', '$2a$10$hash', 'VOLUNTEER'),
    (11, 'Sneha Kulkarni', 'sneha.donor@ngo.local', '$2a$10$hash', 'DONOR'),
    (12, 'Arjun Menon', 'arjun.donor@ngo.local', '$2a$10$hash', 'DONOR');

INSERT INTO volunteer_profiles (
    id, user_id, skills_summary, interests, availability, approval_status, approved_at, approved_by
) VALUES
    (1, 7, 'Event planning and outreach', 'Food security', 'Weekends', 'APPROVED', TIMESTAMP '2027-01-05 09:00:00', 1),
    (2, 8, 'Medical first aid and field surveys', 'Rural health', 'Weekdays', 'APPROVED', TIMESTAMP '2027-01-08 11:30:00', 2),
    (3, 9, 'Community outreach and first aid', 'Education and health', 'Saturdays', 'APPROVED', TIMESTAMP '2027-01-12 15:00:00', 3),
    (4, 10, 'Warehouse logistics and inventory', 'Supply chain', 'Evenings', 'PENDING', NULL, NULL);

INSERT INTO skills (id, name) VALUES
    (1, 'Event Planning'),
    (2, 'Community Outreach'),
    (3, 'First Aid'),
    (4, 'Logistics & Supply');

INSERT INTO volunteer_skills (volunteer_profile_id, skill_id) VALUES
    (1, 1),
    (1, 2),
    (2, 2),
    (2, 3),
    (3, 1),
    (3, 3),
    (4, 4);

INSERT INTO campaigns (
    id, title, description, target_amount, start_date, end_date, status, created_by
) VALUES
    (1, 'Community Food Garden', 'Raised beds and fresh produce', 25000.00, '2027-01-15', '2027-06-30', 'ACTIVE', 2),
    (2, 'Clean Water Wells', 'Safe drinking water borewells', 40000.00, '2027-01-10', '2027-05-31', 'ACTIVE', 3),
    (3, 'Winter Blanket Drive', 'Warm blankets for night shelters', 10000.00, '2026-11-01', '2026-12-31', 'COMPLETED', 2),
    (4, 'Back-to-School Kits', 'Books and backpacks for students', 18000.00, '2027-02-01', '2027-08-31', 'DRAFT', 2);

INSERT INTO donations (id, donor_id, campaign_id, amount, status, donated_at) VALUES
    (1, 4, 1, 5000.00, 'CONFIRMED', TIMESTAMP '2027-01-20 10:30:00'),
    (2, 5, 1, 12500.00, 'CONFIRMED', TIMESTAMP '2027-02-05 14:15:00'),
    (3, 6, 2, 15000.00, 'CONFIRMED', TIMESTAMP '2027-02-14 09:00:00'),
    (4, 4, 2, 7500.00, 'CONFIRMED', TIMESTAMP '2027-03-01 16:45:00'),
    (5, 5, 3, 10500.00, 'CONFIRMED', TIMESTAMP '2027-03-10 11:20:00'),
    (6, 6, NULL, 2500.00, 'CONFIRMED', TIMESTAMP '2027-03-18 18:00:00'),
    (7, 7, 1, 1000.00, 'PENDING', TIMESTAMP '2027-03-22 12:00:00'),
    (8, 12, 2, 4000.00, 'REFUNDED', TIMESTAMP '2027-02-20 15:00:00'),
    (9, 4, 1, 3000.00, 'CANCELLED', TIMESTAMP '2027-02-25 10:00:00');

INSERT INTO events (
    id, title, description, location, event_date, capacity, status, coordinator_id
) VALUES
    (1, 'Garden Build Day', 'Install beds and irrigation', 'Riverside Community Center', TIMESTAMP '2027-03-20 09:00:00', 20, 'OPEN', 2),
    (2, 'Water Pump Survey', 'Inspect rural hand pumps', 'North District Clinic', TIMESTAMP '2027-03-28 08:30:00', 2, 'FULL', 3),
    (3, 'Winter Coat Sorting', 'Sort donated blankets and coats', 'Central Warehouse', TIMESTAMP '2026-12-12 10:00:00', 15, 'COMPLETED', 2),
    (4, 'Spring Donor Gala', 'Annual donor appreciation dinner', 'City Hall', TIMESTAMP '2027-04-15 18:00:00', 50, 'DRAFT', 3);

INSERT INTO event_registrations (
    id, event_id, volunteer_profile_id, registration_status, attendance, registered_at, reviewed_at, reviewed_by
) VALUES
    (1, 1, 1, 'APPROVED', 'PRESENT', TIMESTAMP '2027-01-22 14:00:00', TIMESTAMP '2027-01-22 14:10:00', 2),
    (2, 1, 2, 'APPROVED', 'ABSENT', TIMESTAMP '2027-01-23 10:00:00', TIMESTAMP '2027-01-23 10:30:00', 2),
    (3, 2, 1, 'APPROVED', 'NOT_RECORDED', TIMESTAMP '2027-02-10 09:00:00', TIMESTAMP '2027-02-10 09:20:00', 3),
    (4, 2, 2, 'APPROVED', 'NOT_RECORDED', TIMESTAMP '2027-02-11 11:00:00', TIMESTAMP '2027-02-11 11:15:00', 3),
    (5, 3, 1, 'APPROVED', 'PRESENT', TIMESTAMP '2026-12-01 09:00:00', TIMESTAMP '2026-12-01 09:30:00', 2),
    (6, 3, 4, 'PENDING', 'NOT_RECORDED', TIMESTAMP '2026-12-05 16:00:00', NULL, NULL);

INSERT INTO notifications (id, recipient_id, title, message, type, read_at) VALUES
    (1, 4, 'Donation Confirmed', 'Your donation of 5000.00 was confirmed.', 'DONATION', TIMESTAMP '2027-01-20 11:00:00'),
    (2, 5, 'Donation Confirmed', 'Your donation of 12500.00 was confirmed.', 'DONATION', NULL),
    (3, 7, 'Event Approved', 'You are approved for Garden Build Day.', 'EVENT', NULL),
    (4, 10, 'Profile Under Review', 'Your volunteer profile is pending approval.', 'VOLUNTEER', NULL),
    (5, 2, 'Campaign Milestone', 'Community Food Garden reached 70% of target.', 'CAMPAIGN', NULL),
    (6, 1, 'Welcome to HopeHub', 'System workspace initialized.', 'SYSTEM', TIMESTAMP '2027-01-01 08:00:00');

-- ============================================================================
-- 3. TEN TRAINER-GIVEN BUSINESS QUESTIONS
-- ============================================================================

-- Q1: Donors (role = 'DONOR') with zero CONFIRMED donations, showing total
--     donation attempts so zero-row donors and refunded-only donors differ.
SELECT u.id AS donor_id,
       u.name AS donor_name,
       u.email,
       COUNT(d.id) AS total_attempts
FROM users AS u
LEFT JOIN donations AS d ON d.donor_id = u.id
WHERE u.role = 'DONOR'
GROUP BY u.id, u.name, u.email
HAVING SUM(CASE WHEN d.status = 'CONFIRMED' THEN 1 ELSE 0 END) = 0
ORDER BY u.name ASC;

-- Q2: Campaign fundraising progress (including campaigns with zero donations).
SELECT c.id AS campaign_id,
       c.title,
       c.status,
       c.target_amount,
       COUNT(d.id) AS confirmed_donations,
       ROUND(COALESCE(SUM(d.amount), 0.00), 2) AS raised_amount,
       ROUND(COALESCE(SUM(d.amount), 0.00) * 100.0 / c.target_amount, 2) AS completion_pct
FROM campaigns AS c
LEFT JOIN donations AS d
       ON d.campaign_id = c.id
      AND d.status = 'CONFIRMED'
GROUP BY c.id, c.title, c.status, c.target_amount
ORDER BY raised_amount DESC, c.title ASC;

-- Q3: High-performing campaigns with >= 15,000.00 raised AND >= 10,000.00
--     average confirmed donation (HAVING filter on aggregates).
SELECT c.id AS campaign_id,
       c.title,
       COUNT(d.id) AS confirmed_donations,
       ROUND(SUM(d.amount), 2) AS raised_amount,
       ROUND(AVG(d.amount), 2) AS avg_donation
FROM campaigns AS c
JOIN donations AS d ON d.campaign_id = c.id
WHERE d.status = 'CONFIRMED'
GROUP BY c.id, c.title
HAVING SUM(d.amount) >= 15000.00
   AND AVG(d.amount) >= 10000.00
ORDER BY raised_amount DESC;

-- Q4: Volunteer approval audit showing volunteer details alongside the
--     approving staff member's name and role (self-join through users).
SELECT v_user.name AS volunteer_name,
       vp.approval_status,
       vp.skills_summary,
       COALESCE(approver.name, 'Pending Review') AS approver_name,
       COALESCE(approver.role, 'UNASSIGNED') AS approver_role
FROM volunteer_profiles AS vp
JOIN users AS v_user ON v_user.id = vp.user_id
LEFT JOIN users AS approver ON approver.id = vp.approved_by
ORDER BY vp.approval_status ASC, v_user.name ASC;

-- Q5: Unified NGO initiative directory combining Campaigns and Events with
--     their status and owner/coordinator name (UNION).
SELECT 'Campaign' AS entity_type,
       c.title,
       c.status,
       u.name AS owner_name
FROM campaigns AS c
JOIN users AS u ON u.id = c.created_by
UNION
SELECT 'Event' AS entity_type,
       e.title,
       e.status,
       u.name AS owner_name
FROM events AS e
JOIN users AS u ON u.id = e.coordinator_id
ORDER BY entity_type ASC, title ASC;

-- Q6: Donor ranking by total CONFIRMED spend using DENSE_RANK() and share %.
WITH donor_totals AS (
    SELECT u.id AS donor_id,
           u.name AS donor_name,
           COUNT(d.id) AS confirmed_gifts,
           ROUND(SUM(d.amount), 2) AS total_donated
    FROM users AS u
    JOIN donations AS d ON d.donor_id = u.id
    WHERE d.status = 'CONFIRMED'
    GROUP BY u.id, u.name
)
SELECT DENSE_RANK() OVER (ORDER BY total_donated DESC) AS spend_rank,
       donor_name,
       confirmed_gifts,
       total_donated,
       ROUND(total_donated * 100.0 / SUM(total_donated) OVER (), 2) AS share_of_total_pct
FROM donor_totals
ORDER BY spend_rank ASC, donor_name ASC;

-- Q7: Monthly confirmed donation trend for 2027 (gift count, distinct donors,
--     total raised, and average gift size).
SELECT CONCAT(YEAR(donated_at), '-', LPAD(MONTH(donated_at), 2, '0')) AS donation_month,
       COUNT(*) AS donation_count,
       COUNT(DISTINCT donor_id) AS distinct_donors,
       ROUND(SUM(amount), 2) AS monthly_total,
       ROUND(AVG(amount), 2) AS avg_donation
FROM donations
WHERE status = 'CONFIRMED'
  AND donated_at >= TIMESTAMP '2027-01-01 00:00:00'
  AND donated_at < TIMESTAMP '2028-01-01 00:00:00'
GROUP BY CONCAT(YEAR(donated_at), '-', LPAD(MONTH(donated_at), 2, '0'))
ORDER BY donation_month ASC;

-- Q8: Event capacity utilization and volunteer attendance rate.
SELECT e.id AS event_id,
       e.title,
       e.status,
       e.capacity,
       SUM(CASE WHEN er.registration_status = 'APPROVED' THEN 1 ELSE 0 END) AS approved_volunteers,
       e.capacity - SUM(CASE WHEN er.registration_status = 'APPROVED' THEN 1 ELSE 0 END) AS remaining_seats,
       SUM(CASE WHEN er.registration_status = 'APPROVED' AND er.attendance = 'PRESENT' THEN 1 ELSE 0 END) AS present_count,
       ROUND(
           COALESCE(
               SUM(CASE WHEN er.registration_status = 'APPROVED' AND er.attendance = 'PRESENT' THEN 1 ELSE 0 END) * 100.0
               / NULLIF(SUM(CASE WHEN er.registration_status = 'APPROVED' THEN 1 ELSE 0 END), 0),
               0.00
           ),
           2
       ) AS attendance_rate_pct
FROM events AS e
LEFT JOIN event_registrations AS er ON er.event_id = e.id
GROUP BY e.id, e.title, e.status, e.capacity, e.event_date
ORDER BY e.event_date ASC;

-- Q9: Confirmed donations strictly above the overall average confirmed gift.
SELECT d.id AS donation_id,
       u.name AS donor_name,
       COALESCE(c.title, 'Unrestricted General Fund') AS campaign_title,
       d.amount,
       d.donated_at
FROM donations AS d
JOIN users AS u ON u.id = d.donor_id
LEFT JOIN campaigns AS c ON c.id = d.campaign_id
WHERE d.status = 'CONFIRMED'
  AND d.amount > (
      SELECT AVG(amount)
      FROM donations
      WHERE status = 'CONFIRMED'
  )
ORDER BY d.amount DESC, d.id ASC;

-- Q10: Approved volunteers who have zero approved event registrations (NOT EXISTS),
--      along with their aggregated skill list.
SELECT u.name AS volunteer_name,
       vp.skills_summary,
       GROUP_CONCAT(s.name ORDER BY s.name SEPARATOR ', ') AS verified_skills
FROM volunteer_profiles AS vp
JOIN users AS u ON u.id = vp.user_id
LEFT JOIN volunteer_skills AS vs ON vs.volunteer_profile_id = vp.id
LEFT JOIN skills AS s ON s.id = vs.skill_id
WHERE vp.approval_status = 'APPROVED'
  AND NOT EXISTS (
      SELECT 1
      FROM event_registrations AS er
      WHERE er.volunteer_profile_id = vp.id
        AND er.registration_status = 'APPROVED'
  )
GROUP BY vp.id, u.name, vp.skills_summary
ORDER BY u.name ASC;

-- ============================================================================
-- 4. RUBRIC EXTRAS: VIEW, EXPLAIN, CONSTRAINTS, AND SAFE TRANSACTIONAL UPDATE
-- ============================================================================

CREATE OR REPLACE VIEW v_campaign_fundraising_summary AS
SELECT c.id AS campaign_id,
       c.title,
       c.status,
       c.target_amount,
       COUNT(d.id) AS confirmed_donations,
       ROUND(COALESCE(SUM(d.amount), 0.00), 2) AS raised_amount,
       ROUND(COALESCE(SUM(d.amount), 0.00) * 100.0 / c.target_amount, 2) AS completion_pct
FROM campaigns AS c
LEFT JOIN donations AS d
       ON d.campaign_id = c.id
      AND d.status = 'CONFIRMED'
GROUP BY c.id, c.title, c.status, c.target_amount;

SELECT * FROM v_campaign_fundraising_summary ORDER BY raised_amount DESC, title ASC;

EXPLAIN
SELECT id, amount, status, donated_at
FROM donations
WHERE donor_id = 4
  AND donated_at >= TIMESTAMP '2027-01-01 00:00:00';

-- Constraint rejection probe (MySQL stored procedure catches expected errors).
DROP PROCEDURE IF EXISTS verify_ngo_constraints;
DELIMITER $$
CREATE PROCEDURE verify_ngo_constraints()
BEGIN
    DECLARE constraint_outcome VARCHAR(120);

    CREATE TEMPORARY TABLE IF NOT EXISTS constraint_results (
        check_name VARCHAR(60),
        outcome VARCHAR(120)
    );
    TRUNCATE TABLE constraint_results;

    BEGIN
        DECLARE EXIT HANDLER FOR SQLEXCEPTION
            SET constraint_outcome = 'Rejected as expected';
        SET constraint_outcome = 'UNEXPECTEDLY ACCEPTED';
        INSERT INTO donations (donor_id, campaign_id, amount, status, donated_at)
        VALUES (4, 1, -100.00, 'CONFIRMED', TIMESTAMP '2027-03-25 10:00:00');
    END;
    INSERT INTO constraint_results VALUES ('chk_donation_amount (> 0)', constraint_outcome);

    BEGIN
        DECLARE EXIT HANDLER FOR SQLEXCEPTION
            SET constraint_outcome = 'Rejected as expected';
        SET constraint_outcome = 'UNEXPECTEDLY ACCEPTED';
        INSERT INTO campaigns (title, target_amount, start_date, end_date, status, created_by)
        VALUES ('Invalid Date Campaign', 5000.00, '2027-06-01', '2027-05-01', 'DRAFT', 2);
    END;
    INSERT INTO constraint_results VALUES ('chk_campaign_dates (end >= start)', constraint_outcome);

    BEGIN
        DECLARE EXIT HANDLER FOR SQLEXCEPTION
            SET constraint_outcome = 'Rejected as expected';
        SET constraint_outcome = 'UNEXPECTEDLY ACCEPTED';
        INSERT INTO event_registrations (
            event_id, volunteer_profile_id, registration_status, attendance, registered_at
        ) VALUES (1, 1, 'PENDING', 'NOT_RECORDED', TIMESTAMP '2027-03-25 10:00:00');
    END;
    INSERT INTO constraint_results VALUES ('uk_event_registration (unique)', constraint_outcome);

    SELECT * FROM constraint_results;
END$$
DELIMITER ;

CALL verify_ngo_constraints();
DROP PROCEDURE verify_ngo_constraints;

-- Safe transactional confirmation with row lock and rollback.
START TRANSACTION;
SELECT id, donor_id, amount, status FROM donations WHERE id = 7 FOR UPDATE;
UPDATE donations SET status = 'CONFIRMED' WHERE id = 7;
SELECT id, donor_id, amount, status AS temporary_status FROM donations WHERE id = 7;
ROLLBACK;

SELECT id, donor_id, amount, status AS restored_status FROM donations WHERE id = 7;
