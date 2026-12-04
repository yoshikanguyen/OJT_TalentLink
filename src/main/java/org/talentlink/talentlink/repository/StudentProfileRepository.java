package org.talentlink.talentlink.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.talentlink.talentlink.entity.StudentProfile;

import java.util.List;
import java.util.Optional;

public interface StudentProfileRepository extends JpaRepository<StudentProfile, Long> {

    Optional<StudentProfile> findByUser_Id(Long userId);

    @Query("""
            SELECT sp
            FROM StudentProfile sp
            JOIN FETCH sp.user u
            WHERE UPPER(sp.privacyStatus) = 'PUBLIC'
              AND u.isActive = true
            ORDER BY sp.createdAt DESC, sp.id DESC
            """)
    List<StudentProfile> findAllPublicActiveWithUser();

    @Query("""
            SELECT sp
            FROM StudentProfile sp
            JOIN FETCH sp.user u
            WHERE sp.id = :id
            """)
    Optional<StudentProfile> findByIdWithUser(@Param("id") Long id);
}