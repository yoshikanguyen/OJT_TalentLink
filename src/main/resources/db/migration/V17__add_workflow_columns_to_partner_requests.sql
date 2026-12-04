ALTER TABLE partner_requests
    ADD COLUMN rejection_reason VARCHAR(1000) NULL AFTER status,
    ADD COLUMN cancellation_reason VARCHAR(1000) NULL AFTER rejection_reason,
    ADD COLUMN forwarded_by_user_id BIGINT NULL AFTER cancellation_reason,
    ADD COLUMN forwarded_at DATETIME NULL AFTER forwarded_by_user_id,
    ADD COLUMN responded_at DATETIME NULL AFTER forwarded_at,
    ADD COLUMN cancelled_at DATETIME NULL AFTER responded_at,
    ADD INDEX idx_partner_requests_status (status),
    ADD CONSTRAINT fk_partner_requests_forwarded_by
        FOREIGN KEY (forwarded_by_user_id) REFERENCES users (id) ON DELETE SET NULL;