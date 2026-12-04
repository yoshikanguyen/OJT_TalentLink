CREATE TABLE profile_review_logs (
                                     id BIGINT AUTO_INCREMENT PRIMARY KEY,
                                     student_profile_id BIGINT NOT NULL,
                                     reviewer_id BIGINT NOT NULL,
                                     decision VARCHAR(20) NOT NULL,
                                     reason TEXT NULL,
                                     created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                     CONSTRAINT fk_review_logs_student_profile
                                         FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id)
                                             ON DELETE CASCADE,
                                     CONSTRAINT fk_review_logs_reviewer
                                         FOREIGN KEY (reviewer_id) REFERENCES users (id)
);

CREATE INDEX idx_review_logs_profile_created
    ON profile_review_logs (student_profile_id, created_at DESC);