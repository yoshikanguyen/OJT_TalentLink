CREATE TABLE partner_shortlists (
                                    id BIGINT NOT NULL AUTO_INCREMENT,
                                    partner_user_id BIGINT NOT NULL,
                                    student_profile_id BIGINT NOT NULL,
                                    note TEXT NULL,
                                    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                    updated_at DATETIME NULL,
                                    CONSTRAINT pk_partner_shortlists PRIMARY KEY (id),
                                    CONSTRAINT uq_partner_shortlists_partner_student
                                        UNIQUE (partner_user_id, student_profile_id),
                                    CONSTRAINT fk_partner_shortlists_partner_user
                                        FOREIGN KEY (partner_user_id) REFERENCES users (id),
                                    CONSTRAINT fk_partner_shortlists_student_profile
                                        FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id)
                                            ON DELETE CASCADE,
                                    INDEX idx_partner_shortlists_partner_created
                                        (partner_user_id, created_at DESC),
                                    INDEX idx_partner_shortlists_student_profile
                                        (student_profile_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;