package org.talentlink.talentlink.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.talentlink.talentlink.entity.ProfileReviewLog;
import org.talentlink.talentlink.entity.ProfileReviewLog.ReviewDecision;

import java.util.List;
import java.util.Optional;

public interface ProfileReviewLogRepository extends JpaRepository<ProfileReviewLog, Long> {

    List<ProfileReviewLog> findByStudentProfile_IdOrderByCreatedAtDesc(Long studentProfileId);

    Optional<ProfileReviewLog> findTopByStudentProfile_IdAndDecisionOrderByCreatedAtDesc(
            Long studentProfileId,
            ReviewDecision decision
    );
}