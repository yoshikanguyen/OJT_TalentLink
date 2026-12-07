package org.talentlink.talentlink.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.talentlink.talentlink.entity.User;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    interface DailyRegistrationProjection {
        LocalDate getRegDate();
        Long getTotal();
    }

    Optional<User> findByEmailIgnoreCase(String email);

    @Query("""
            SELECT u FROM User u
            WHERE (:keyword IS NULL OR :keyword = ''
                   OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%'))
                   OR LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))
              AND (:roleId IS NULL OR u.roleId = :roleId)
              AND (:isActive IS NULL OR u.isActive = :isActive)
            ORDER BY u.id DESC
            """)
    Page<User> searchUsers(
            @Param("keyword") String keyword,
            @Param("roleId") Long roleId,
            @Param("isActive") Boolean isActive,
            Pageable pageable
    );

    @Query("""
            SELECT CAST(u.createdAt AS LocalDate) AS regDate, COUNT(u) AS total
            FROM User u
            WHERE u.createdAt >= :since
            GROUP BY CAST(u.createdAt AS LocalDate)
            ORDER BY CAST(u.createdAt AS LocalDate) ASC
            """)
    List<DailyRegistrationProjection> countDailyRegistrationsSince(@Param("since") LocalDateTime since);
}