package org.talentlink.talentlink.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.enums.RequestStatus;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface PartnerRequestRepository extends JpaRepository<PartnerRequest, Long> {

    interface RequestStatusCountProjection {
        RequestStatus getStatus();
        Long getTotal();
    }

    boolean existsByPartnerUser_IdAndStudentProfile_IdAndStatusIn(
            Long partnerUserId,
            Long studentProfileId,
            Collection<RequestStatus> statuses
    );

    @EntityGraph(attributePaths = {"studentProfile", "studentProfile.user"})
    Page<PartnerRequest> findByPartnerUser_IdOrderByCreatedAtDesc(Long partnerUserId, Pageable pageable);

    @EntityGraph(attributePaths = {"studentProfile", "studentProfile.user"})
    Page<PartnerRequest> findByPartnerUser_IdAndStatusOrderByCreatedAtDesc(
            Long partnerUserId,
            RequestStatus status,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"studentProfile", "studentProfile.user"})
    Optional<PartnerRequest> findByIdAndPartnerUser_Id(Long id, Long partnerUserId);

    // --- Bổ sung cho Admin ---
    @EntityGraph(attributePaths = {"partnerUser", "studentProfile", "studentProfile.user"})
    Page<PartnerRequest> findAllByOrderByCreatedAtDesc(Pageable pageable);

    @EntityGraph(attributePaths = {"partnerUser", "studentProfile", "studentProfile.user"})
    Page<PartnerRequest> findByStatusOrderByCreatedAtDesc(RequestStatus status, Pageable pageable);

    // --- Bổ sung cho Student ---
    @EntityGraph(attributePaths = {"partnerUser", "studentProfile", "studentProfile.user"})
    Page<PartnerRequest> findByStudentProfile_IdAndStatusInOrderByCreatedAtDesc(
            Long studentProfileId,
            Collection<RequestStatus> statuses,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {"partnerUser", "studentProfile", "studentProfile.user"})
    Page<PartnerRequest> findByStudentProfile_IdAndStatusOrderByCreatedAtDesc(
            Long studentProfileId,
            RequestStatus status,
            Pageable pageable
    );

    // --- Thống kê cho Admin Dashboard ---
    @Query("""
            SELECT r.status AS status, COUNT(r) AS total
            FROM PartnerRequest r
            GROUP BY r.status
            """)
    List<RequestStatusCountProjection> countByStatusGrouped();
}