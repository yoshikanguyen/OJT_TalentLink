package org.talentlink.talentlink.repository;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.talentlink.talentlink.entity.PartnerProfile;

import java.util.Optional;

public interface PartnerProfileRepository extends JpaRepository<PartnerProfile, Long> {

    @EntityGraph(attributePaths = {"company", "user"})
    Optional<PartnerProfile> findByUser_Id(Long userId);
}
