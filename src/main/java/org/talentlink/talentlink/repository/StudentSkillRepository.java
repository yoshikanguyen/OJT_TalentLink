package org.talentlink.talentlink.repository;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.talentlink.talentlink.entity.StudentSkill;
import org.talentlink.talentlink.entity.StudentSkillId;

import java.util.List;
import java.util.Optional;

public interface StudentSkillRepository extends JpaRepository<StudentSkill, StudentSkillId> {

    interface TopSkillProjection {
        String getSkillName();
        String getCategory();
        Long getTotal();
    }

    List<StudentSkill> findAllById_StudentIdOrderBySkill_NameAsc(Long studentId);

    Optional<StudentSkill> findById_StudentIdAndId_SkillId(Long studentId, Long skillId);

    boolean existsById_StudentIdAndId_SkillId(Long studentId, Long skillId);

    @Query("""
            SELECT s.name AS skillName, s.category AS category, COUNT(ss) AS total
            FROM StudentSkill ss
            JOIN ss.skill s
            GROUP BY s.id, s.name, s.category
            ORDER BY COUNT(ss) DESC, s.name ASC
            """)
    List<TopSkillProjection> findTopSkillsGrouped(Pageable pageable);
}