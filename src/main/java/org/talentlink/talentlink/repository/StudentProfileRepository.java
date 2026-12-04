package org.talentlink.talentlink.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.talentlink.talentlink.entity.StudentProfile;

import java.util.List;
import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByUser_Id(Long userId);

    @Query("SELECT sp FROM StudentProfile sp WHERE LOWER(sp.privacyStatus) = LOWER(:privacyStatus)")
    Page<StudentProfile> findByPrivacyStatusIgnoreCase(@Param("privacyStatus") String privacyStatus, Pageable pageable);
}
