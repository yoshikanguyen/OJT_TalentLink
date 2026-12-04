package org.talentlink.talentlink.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.talentlink.talentlink.dto.CandidateSearchCriteria;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.StudentProfileRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class CandidateSearchServiceTest {

    @Mock
    private StudentProfileRepository studentProfileRepository;

    private CandidateSearchService candidateSearchService;

    @BeforeEach
    void setUp() {
        candidateSearchService = new CandidateSearchService(studentProfileRepository);
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchPublicCandidates_whenNewestSort_shouldClampPageAndSizeAndSortDescByCreatedAt() {
        StudentProfile p1 = createCandidate(1L, "Nguyễn Văn A", "Backend Java", "Hồ Chí Minh", true);
        Page<StudentProfile> expectedPage = new PageImpl<>(List.of(p1));

        when(studentProfileRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(expectedPage);

        CandidateSearchCriteria criteria = new CandidateSearchCriteria();
        criteria.setKeyword("  Java  ");
        criteria.setLocation("Hồ Chí Minh");
        criteria.setSort("newest");
        criteria.setPage(-2);
        criteria.setSize(100);

        Page<StudentProfile> result = candidateSearchService.searchPublicCandidates(criteria);

        assertEquals(1, result.getContent().size());
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(studentProfileRepository).findAll(any(Specification.class), pageableCaptor.capture());

        Pageable usedPageable = pageableCaptor.getValue();
        assertEquals(0, usedPageable.getPageNumber());
        assertEquals(50, usedPageable.getPageSize());
        assertEquals(Sort.Direction.DESC, usedPageable.getSort().getOrderFor("createdAt").getDirection());
    }

    @Test
    @SuppressWarnings("unchecked")
    void searchPublicCandidates_whenSortByCompletion_shouldOrderByHighestCompletionFirstAndPaginate() {
        StudentProfile partialCandidate = createCandidate(1L, "Ứng viên A", "Java", null, false); // 40%
        StudentProfile fullCandidate = createCandidate(2L, "Ứng viên B", "Spring Boot", "Hà Nội", true); // 100%

        when(studentProfileRepository.findAll(any(Specification.class), eq(Sort.by(Sort.Direction.DESC, "id"))))
                .thenReturn(List.of(partialCandidate, fullCandidate));

        CandidateSearchCriteria criteria = new CandidateSearchCriteria();
        criteria.setSort("completion");
        criteria.setPage(0);
        criteria.setSize(1);

        Page<StudentProfile> result = candidateSearchService.searchPublicCandidates(criteria);

        assertEquals(2, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(2L, result.getContent().get(0).getId());
        assertEquals(100, candidateSearchService.calculateCompletionScore(fullCandidate));
        assertEquals(40, candidateSearchService.calculateCompletionScore(partialCandidate));
    }

    @Test
    void getNormalizedSkillRequirements_shouldSkipNullSkillAndNegativeMinLevel() {
        CandidateSearchCriteria criteria = new CandidateSearchCriteria();
        criteria.setSkillIds(Arrays.asList(1L, null, 2L, 3L));
        criteria.setMinLevels(Arrays.asList(3, 5, -1));

        List<CandidateSearchCriteria.SkillRequirement> normalized = criteria.getNormalizedSkillRequirements();

        assertEquals(3, normalized.size());
        assertEquals(1L, normalized.get(0).skillId());
        assertEquals(3, normalized.get(0).minLevel());
        assertEquals(2L, normalized.get(1).skillId());
        assertNull(normalized.get(1).minLevel());
        assertEquals(3L, normalized.get(2).skillId());
        assertNull(normalized.get(2).minLevel());
    }

    private StudentProfile createCandidate(Long id, String fullName, String position, String location, boolean fullInfo) {
        User user = new User();
        user.setId(id * 10);
        user.setFullName(fullName);
        user.setDesiredPosition(position);
        user.setDesiredLocation(location);

        if (fullInfo) {
            user.setPhone("0901234567");
            user.setDateOfBirth(LocalDate.of(2002, 5, 15));
            user.setBio("Sinh viên năm cuối định hướng Backend / BrSE");
            user.setAvatarUrl("/uploads/avatars/avatar.png");
        }

        StudentProfile profile = new StudentProfile();
        profile.setId(id);
        profile.setUser(user);
        profile.setPrivacyStatus("PUBLIC");
        return profile;
    }
}