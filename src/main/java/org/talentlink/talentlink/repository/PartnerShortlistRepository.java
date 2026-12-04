package org.talentlink.talentlink.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.talentlink.talentlink.entity.PartnerShortlist;

import java.util.List;
import java.util.Optional;

public interface PartnerShortlistRepository extends JpaRepository<PartnerShortlist, Long> {

    Optional<PartnerShortlist> findByPartnerUser_IdAndStudentProfile_Id(Long partnerUserId, Long studentProfileId);

    boolean existsByPartnerUser_IdAndStudentProfile_Id(Long partnerUserId, Long studentProfileId);

    Page<PartnerShortlist> findByPartnerUser_IdOrderByCreatedAtDesc(Long partnerUserId, Pageable pageable);

    List<PartnerShortlist> findByPartnerUser_Id(Long partnerUserId);
}