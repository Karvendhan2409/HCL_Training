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

CREATE INDEX idx_notifications_recipient_created
    ON notifications (recipient_id, created_at);

INSERT INTO notifications (recipient_id, title, message, type)
SELECT id, 'Welcome to HopeHub', 'Your workspace is ready. Review your profile and current activity.', 'SYSTEM'
FROM users;
