CREATE TABLE partner_requests (
                                  id BIGINT NOT NULL AUTO_INCREMENT,
                                  partner_user_id BIGINT NOT NULL,
                                  student_profile_id BIGINT NOT NULL,
                                  position VARCHAR(150) NOT NULL,
                                  mode VARCHAR(20) NOT NULL,
                                  proposed_at DATETIME NOT NULL,
                                  note VARCHAR(1000) NULL,
                                  status VARCHAR(30) NOT NULL,
                                  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
                                  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                  PRIMARY KEY (id),
                                  INDEX idx_partner_requests_partner_status (partner_user_id, status),
                                  INDEX idx_partner_requests_partner_student (partner_user_id, student_profile_id),
                                  CONSTRAINT fk_partner_requests_partner FOREIGN KEY (partner_user_id) REFERENCES users (id) ON DELETE CASCADE,
                                  CONSTRAINT fk_partner_requests_student FOREIGN KEY (student_profile_id) REFERENCES student_profiles (id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;