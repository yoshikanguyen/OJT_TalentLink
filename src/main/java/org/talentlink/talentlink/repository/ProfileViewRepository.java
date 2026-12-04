package org.talentlink.talentlink.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.talentlink.talentlink.entity.ProfileView;

import java.util.List;

public interface ProfileViewRepository extends JpaRepository<ProfileView, Long> {

    long countByStudentProfile_Id(Long studentProfileId);

    List<ProfileView> findTop20ByStudentProfile_IdOrderByViewedAtDesc(Long studentProfileId);
}