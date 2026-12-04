package org.talentlink.talentlink.service;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.talentlink.talentlink.dto.CandidateSearchCriteria;
import org.talentlink.talentlink.dto.CandidateSearchCriteria.SkillRequirement;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.StudentSkill;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.StudentProfileRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

@Service
public class CandidateSearchService {

    private final StudentProfileRepository studentProfileRepository;

    public CandidateSearchService(StudentProfileRepository studentProfileRepository) {
        this.studentProfileRepository = studentProfileRepository;
    }

    @Transactional(readOnly = true)
    public Page<StudentProfile> searchPublicCandidates(CandidateSearchCriteria criteria) {
        CandidateSearchCriteria safeCriteria = (criteria != null) ? criteria : new CandidateSearchCriteria();
        int safePage = Math.max(safeCriteria.getPage(), 0);
        int safeSize = Math.min(Math.max(safeCriteria.getSize(), 1), 50);

        String sortKey = normalizeSort(safeCriteria.getSort());
        Pageable pageable = PageRequest.of(safePage, safeSize, resolveJpaSort(sortKey));

        Specification<StudentProfile> spec = buildSpecification(safeCriteria);

        if ("completion".equals(sortKey)) {
            List<StudentProfile> allMatching = studentProfileRepository.findAll(spec, Sort.by(Sort.Direction.DESC, "id"));
            List<StudentProfile> sorted = allMatching.stream()
                    .sorted(Comparator.comparingInt(this::calculateCompletionScore).reversed()
                            .thenComparing(StudentProfile::getId, Comparator.nullsLast(Comparator.reverseOrder())))
                    .toList();

            int fromIndex = Math.min(safePage * safeSize, sorted.size());
            int toIndex = Math.min(fromIndex + safeSize, sorted.size());
            return new PageImpl<>(sorted.subList(fromIndex, toIndex), pageable, sorted.size());
        }

        return studentProfileRepository.findAll(spec, pageable);
    }

    public int calculateCompletionScore(StudentProfile profile) {
        if (profile == null) {
            return 0;
        }
        int score = 0;
        User user = profile.getUser();
        if (user != null) {
            if (hasText(user.getFullName())) score += 20;
            if (hasText(user.getPhone())) score += 15;
            if (user.getDateOfBirth() != null) score += 10;
            if (hasText(user.getDesiredPosition())) score += 20;
            if (hasText(user.getDesiredLocation())) score += 15;
            if (hasText(user.getBio())) score += 10;
            if (hasText(user.getAvatarUrl())) score += 10;
        }
        return Math.min(score, 100);
    }

    private Specification<StudentProfile> buildSpecification(CandidateSearchCriteria criteria) {
        return (root, query, cb) -> {
            if (query != null) {
                query.distinct(true);
            }

            List<Predicate> predicates = new ArrayList<>();

            // Chỉ lấy hồ sơ công khai
            predicates.add(cb.equal(cb.upper(root.get("privacyStatus")), "PUBLIC"));

            Join<StudentProfile, User> userJoin = root.join("user", JoinType.INNER);

            String keyword = trimToNull(criteria.getKeyword());
            if (keyword != null) {
                String pattern = "%" + keyword.toLowerCase(Locale.ROOT) + "%";
                Predicate matchFullName = cb.like(cb.lower(userJoin.get("fullName")), pattern);
                Predicate matchPosition = cb.like(
                        cb.lower(cb.coalesce(userJoin.get("desiredPosition"), "")),
                        pattern
                );
                predicates.add(cb.or(matchFullName, matchPosition));
            }

            String location = trimToNull(criteria.getLocation());
            if (location != null) {
                String locPattern = "%" + location.toLowerCase(Locale.ROOT) + "%";
                predicates.add(cb.like(
                        cb.lower(cb.coalesce(userJoin.get("desiredLocation"), "")),
                        locPattern
                ));
            }

            List<SkillRequirement> requirements = criteria.getNormalizedSkillRequirements();
            for (SkillRequirement req : requirements) {
                if (query == null) {
                    continue;
                }
                Subquery<Long> skillSubquery = query.subquery(Long.class);
                Root<StudentSkill> ssRoot = skillSubquery.from(StudentSkill.class);

                List<Predicate> subPredicates = new ArrayList<>();
                subPredicates.add(cb.equal(ssRoot.get("id").get("studentId"), root.get("id")));
                subPredicates.add(cb.equal(ssRoot.get("skill").get("id"), req.skillId()));

                if (req.minLevel() != null) {
                    subPredicates.add(cb.greaterThanOrEqualTo(ssRoot.get("proficiencyLevel"), req.minLevel()));
                }

                skillSubquery.select(ssRoot.get("id").get("skillId"))
                        .where(cb.and(subPredicates.toArray(new Predicate[0])));
                predicates.add(cb.exists(skillSubquery));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Sort resolveJpaSort(String sortKey) {
        return switch (sortKey) {
            case "oldest" -> Sort.by(Sort.Direction.ASC, "createdAt");
            default -> Sort.by(Sort.Direction.DESC, "createdAt");
        };
    }

    private String normalizeSort(String rawSort) {
        if (rawSort == null || rawSort.isBlank()) {
            return "newest";
        }
        String lower = rawSort.trim().toLowerCase(Locale.ROOT);
        if ("completion".equals(lower) || "oldest".equals(lower) || "newest".equals(lower)) {
            return lower;
        }
        return "newest";
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
