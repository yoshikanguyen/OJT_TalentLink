package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.talentlink.talentlink.dto.CandidateSearchCriteria;
import org.talentlink.talentlink.entity.Skill;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.repository.SkillRepository;
import org.talentlink.talentlink.service.CandidateSearchService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class CandidateControllerTest {

    @Mock
    private CandidateSearchService candidateSearchService;

    @Mock
    private SkillRepository skillRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        CandidateController controller = new CandidateController(candidateSearchService, skillRepository);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void searchCandidates_shouldKeepQueryParamsAndRenderView() throws Exception {
        StudentProfile profile = new StudentProfile();
        profile.setId(7L);
        profile.setPrivacyStatus("PUBLIC");

        Page<StudentProfile> page = new PageImpl<>(List.of(profile), PageRequest.of(1, 10), 11);
        when(candidateSearchService.searchPublicCandidates(any(CandidateSearchCriteria.class))).thenReturn(page);
        when(candidateSearchService.calculateCompletionScore(profile)).thenReturn(80);
        when(skillRepository.findByIsActiveTrueOrderByNameAsc()).thenReturn(List.of(
                Skill.builder().id(1L).name("Java").isActive(true).build()
        ));

        mockMvc.perform(get("/partner/candidates")
                        .param("keyword", "Java")
                        .param("location", "Hồ Chí Minh")
                        .param("skillIds", "1")
                        .param("minLevels", "3")
                        .param("sort", "completion")
                        .param("page", "1")
                        .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/candidates"))
                .andExpect(model().attributeExists("candidatePage", "candidates", "availableSkills", "criteria", "completionScores"))
                .andExpect(model().attribute("currentPage", 1))
                .andExpect(model().attribute("totalPages", 2));
    }
}