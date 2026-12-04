package org.talentlink.talentlink.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.enums.RequestStatus;

import java.util.Collection;
import java.util.Optional;

public interface PartnerRequestRepository extends JpaRepository<PartnerRequest, Long> {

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
}
