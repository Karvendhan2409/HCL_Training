INSERT INTO users (name, email, password_hash, role)
SELECT 'System Administrator', 'admin@ngo.local', '$2a$10$oyAe1WvhKb6eVjLHEz7If.a7FfPFJcmFrQFvWFc2Xv2mVBP0a3XOS', 'ADMIN'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@ngo.local');

INSERT INTO users (name, email, password_hash, role)
SELECT 'Community Coordinator', 'coordinator@ngo.local', '$2a$10$oyAe1WvhKb6eVjLHEz7If.a7FfPFJcmFrQFvWFc2Xv2mVBP0a3XOS', 'NGO_COORDINATOR'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'coordinator@ngo.local');

INSERT INTO users (name, email, password_hash, role)
SELECT 'Jordan Donor', 'donor@ngo.local', '$2a$10$oyAe1WvhKb6eVjLHEz7If.a7FfPFJcmFrQFvWFc2Xv2mVBP0a3XOS', 'DONOR'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'donor@ngo.local');

INSERT INTO users (name, email, password_hash, role)
SELECT 'Taylor Volunteer', 'volunteer@ngo.local', '$2a$10$oyAe1WvhKb6eVjLHEz7If.a7FfPFJcmFrQFvWFc2Xv2mVBP0a3XOS', 'VOLUNTEER'
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'volunteer@ngo.local');

INSERT INTO volunteer_profiles (
    user_id,
    skills_summary,
    interests,
    availability,
    approval_status,
    approved_at,
    approved_by
)
SELECT
    u.id,
    'Community outreach and event logistics',
    'Education, food security, and neighborhood programs',
    'Weekends and weekday evenings',
    'APPROVED',
    CURRENT_TIMESTAMP,
    (SELECT id FROM users WHERE email = 'admin@ngo.local')
FROM users u
WHERE u.email = 'volunteer@ngo.local'
  AND NOT EXISTS (
      SELECT 1 FROM volunteer_profiles vp WHERE vp.user_id = u.id
  );

INSERT INTO skills (name)
SELECT 'Event Planning'
WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = 'event planning');

INSERT INTO skills (name)
SELECT 'Community Outreach'
WHERE NOT EXISTS (SELECT 1 FROM skills WHERE LOWER(name) = 'community outreach');

INSERT INTO volunteer_skills (volunteer_profile_id, skill_id)
SELECT vp.id, s.id
FROM volunteer_profiles vp
JOIN users u ON u.id = vp.user_id
JOIN skills s ON LOWER(s.name) IN ('event planning', 'community outreach')
WHERE u.email = 'volunteer@ngo.local'
  AND NOT EXISTS (
      SELECT 1
      FROM volunteer_skills existing
      WHERE existing.volunteer_profile_id = vp.id
        AND existing.skill_id = s.id
  );

INSERT INTO campaigns (
    title,
    description,
    target_amount,
    start_date,
    end_date,
    status,
    created_by
)
SELECT
    'Community Food Garden',
    'Fund raised beds, tools, and a season of fresh produce for local families.',
    25000.00,
    '2027-01-15',
    '2027-06-30',
    'ACTIVE',
    u.id
FROM users u
WHERE u.email = 'coordinator@ngo.local'
  AND NOT EXISTS (
      SELECT 1 FROM campaigns WHERE title = 'Community Food Garden'
  );

INSERT INTO campaigns (
    title,
    description,
    target_amount,
    start_date,
    end_date,
    status,
    created_by
)
SELECT
    'Back-to-School Kits',
    'Provide books, supplies, and backpacks to students in need.',
    18000.00,
    '2027-02-01',
    '2027-08-31',
    'DRAFT',
    u.id
FROM users u
WHERE u.email = 'coordinator@ngo.local'
  AND NOT EXISTS (
      SELECT 1 FROM campaigns WHERE title = 'Back-to-School Kits'
  );

INSERT INTO donations (donor_id, campaign_id, amount, status, donated_at)
SELECT
    donor.id,
    campaign.id,
    500.00,
    'CONFIRMED',
    TIMESTAMP '2027-01-20 10:30:00'
FROM users donor
JOIN campaigns campaign ON campaign.title = 'Community Food Garden'
WHERE donor.email = 'donor@ngo.local'
  AND NOT EXISTS (
      SELECT 1
      FROM donations d
      WHERE d.donor_id = donor.id
        AND d.campaign_id = campaign.id
        AND d.amount = 500.00
  );

INSERT INTO events (
    title,
    description,
    location,
    event_date,
    capacity,
    status,
    coordinator_id
)
SELECT
    'Garden Build Day',
    'Help prepare beds, install irrigation, and plant the first season.',
    'Riverside Community Center',
    TIMESTAMP '2027-03-20 09:00:00',
    20,
    'OPEN',
    u.id
FROM users u
WHERE u.email = 'coordinator@ngo.local'
  AND NOT EXISTS (
      SELECT 1 FROM events WHERE title = 'Garden Build Day'
  );

INSERT INTO event_registrations (
    event_id,
    volunteer_profile_id,
    registration_status,
    attendance,
    registered_at,
    reviewed_at,
    reviewed_by
)
SELECT
    e.id,
    vp.id,
    'APPROVED',
    'NOT_RECORDED',
    TIMESTAMP '2027-01-22 14:00:00',
    TIMESTAMP '2027-01-22 14:10:00',
    (SELECT id FROM users WHERE email = 'coordinator@ngo.local')
FROM events e
JOIN volunteer_profiles vp ON vp.user_id = (
    SELECT id FROM users WHERE email = 'volunteer@ngo.local'
)
WHERE e.title = 'Garden Build Day'
  AND NOT EXISTS (
      SELECT 1
      FROM event_registrations er
      WHERE er.event_id = e.id
        AND er.volunteer_profile_id = vp.id
  );
