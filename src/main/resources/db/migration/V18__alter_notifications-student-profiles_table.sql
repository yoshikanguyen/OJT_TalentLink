ALTER TABLE notifications
    CHANGE COLUMN user_id recipient_user_id BIGINT NOT NULL,
    ADD COLUMN type VARCHAR(50) NOT NULL AFTER recipient_user_id,
    ADD COLUMN target_url VARCHAR(500) NOT NULL AFTER message,
    ADD COLUMN read_at DATETIME NULL AFTER is_read;

ALTER TABLE student_profiles MODIFY COLUMN student_code VARCHAR(50) NULL;