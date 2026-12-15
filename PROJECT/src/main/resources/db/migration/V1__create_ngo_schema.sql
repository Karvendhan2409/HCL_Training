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

CREATE INDEX idx_donations_donor ON donations (donor_id);
CREATE INDEX idx_donations_donated_at ON donations (donated_at);
CREATE INDEX idx_donations_donor_donated_at ON donations (donor_id, donated_at);
CREATE INDEX idx_events_event_date ON events (event_date);
CREATE INDEX idx_event_registrations_event ON event_registrations (event_id);
CREATE INDEX idx_event_registrations_volunteer ON event_registrations (volunteer_profile_id);
CREATE INDEX idx_campaigns_status_dates ON campaigns (status, start_date, end_date);
