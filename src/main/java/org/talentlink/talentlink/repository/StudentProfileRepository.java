package org.talentlink.talentlink.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.talentlink.talentlink.entity.StudentProfile;

import java.util.List;
import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long>,
        JpaSpecificationExecutor<StudentProfile> {

    interface PrivacyStatusCountProjection {
        String getPrivacyStatus();
        Long getTotal();
    }

    @Query("SELECT sp FROM StudentProfile sp JOIN FETCH sp.user u WHERE sp.privacyStatus = 'PUBLIC' AND u.isActive = true")
    List<StudentProfile> findAllPublicActiveWithUser();

    @Query("SELECT sp FROM StudentProfile sp JOIN FETCH sp.user WHERE sp.id = :id")
    Optional<StudentProfile> findByIdWithUser(@Param("id") Long id);

    Optional<StudentProfile> findByUser_Id(Long userId);

    Page<StudentProfile> findByPrivacyStatusIgnoreCase(String privacyStatus, Pageable pageable);

    @Query("""
            SELECT sp.privacyStatus AS privacyStatus, COUNT(sp) AS total
            FROM StudentProfile sp
            GROUP BY sp.privacyStatus
            """)
    List<PrivacyStatusCountProjection> countByPrivacyStatusGrouped();
}