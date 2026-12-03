CREATE TABLE profile_views (
                               id BIGINT NOT NULL AUTO_INCREMENT,
                               student_profile_id BIGINT NOT NULL,
                               partner_user_id BIGINT NOT NULL,
                               viewed_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                               CONSTRAINT pk_profile_views PRIMARY KEY (id),
                               CONSTRAINT fk_profile_views_student_profile
                                   FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id)
                                       ON DELETE CASCADE,
                               CONSTRAINT fk_profile_views_partner_user
                                   FOREIGN KEY (partner_user_id) REFERENCES users (id),
                               INDEX idx_profile_views_student_viewed (student_profile_id, viewed_at DESC),
                               INDEX idx_profile_views_partner_user (partner_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;