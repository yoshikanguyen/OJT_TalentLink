package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.repository.SkillRepository;
import org.talentlink.talentlink.service.CandidateSearchService;
import org.talentlink.talentlink.service.PartnerShortlistService;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class ShortlistReviewAndSearchControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PartnerShortlistService partnerShortlistService;

    @MockitoBean
    private CandidateSearchService candidateSearchService;

    @MockitoBean
    private SkillRepository skillRepository;

    // --- SHORTLIST ---

    @Test
    @DisplayName("Partner xem danh sách shortlist trả về view partner/shortlist")
    @WithMockUser(username = "partner@company.vn", roles = "PARTNER")
    void viewShortlist_whenPartner_shouldReturnShortlistView() throws Exception {
        when(partnerShortlistService.getMyShortlist(eq("partner@company.vn"), anyInt(), anyInt()))
                .thenReturn(Page.empty());

        mockMvc.perform(get("/partner/shortlist"))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/shortlist"))
                .andExpect(model().attributeExists("shortlistPage", "items"));
    }

    @Test
    @DisplayName("Student gọi endpoint thêm shortlist bị từ chối quyền (403)")
    @WithMockUser(username = "student@talentlink.local", roles = "STUDENT")
    void addShortlist_whenStudentRole_shouldReturnForbidden() throws Exception {
        mockMvc.perform(post("/partner/shortlist/add")
                        .with(csrf())
                        .param("studentProfileId", "10"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Partner thêm shortlist trùng lặp yêu cầu xác nhận redirect kèm flash confirmation")
    @WithMockUser(username = "partner@company.vn", roles = "PARTNER")
    void addShortlist_whenDuplicateNeedsConfirmation_shouldRedirectWithConfirmAttributes() throws Exception {
        when(partnerShortlistService.addOrResolveDuplicate(
                eq(10L), eq("Ghi chú mới"), isNull(), eq("partner@company.vn")
        )).thenReturn(PartnerShortlistService.ShortlistAddResult.confirmationNeeded(10L, "Ghi chú cũ", "Ghi chú mới"));

        mockMvc.perform(post("/partner/shortlist/add")
                        .with(csrf())
                        .param("studentProfileId", "10")
                        .param("note", "Ghi chú mới")
                        .param("redirectUrl", "/partner/candidates"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/candidates"))
                .andExpect(flash().attribute("shortlistConfirmRequired", true))
                .andExpect(flash().attribute("existingNote", "Ghi chú cũ"));
    }

    @Test
    @DisplayName("Partner thêm hồ sơ PRIVATE vào shortlist bị chặn bởi exception handler")
    @WithMockUser(username = "partner@company.vn", roles = "PARTNER")
    void addShortlist_whenProfileNotPublic_shouldHandleError() throws Exception {
        when(partnerShortlistService.addOrResolveDuplicate(
                eq(10L), isNull(), isNull(), eq("partner@company.vn")
        )).thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Hồ sơ không ở trạng thái công khai"));

        mockMvc.perform(post("/partner/shortlist/add")
                        .with(csrf())
                        .param("studentProfileId", "10"))
                .andExpect(status().isInternalServerError());
    }

    // --- TÌM ỨNG VIÊN ---

    @Test
    @DisplayName("Partner tìm kiếm ứng viên trả về view partner/candidates và model đầy đủ")
    @WithMockUser(username = "partner@company.vn", roles = "PARTNER")
    void searchCandidates_whenPartner_shouldReturnCandidatesView() throws Exception {
        StudentProfile profile = new StudentProfile();
        profile.setId(10L);

        when(candidateSearchService.searchPublicCandidates(any()))
                .thenReturn(new PageImpl<>(List.of(profile)));
        when(skillRepository.findByIsActiveTrueOrderByNameAsc()).thenReturn(List.of());
        when(candidateSearchService.calculateCompletionScore(profile)).thenReturn(85);

        mockMvc.perform(get("/partner/candidates")
                        .param("keyword", "Java")
                        .param("location", "HCM"))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/candidates"))
                .andExpect(model().attributeExists("candidatePage", "candidates", "completionScores"));
    }

    @Test
    @DisplayName("Student truy cập trang tìm ứng viên của partner bị từ chối quyền (403)")
    @WithMockUser(username = "student@talentlink.local", roles = "STUDENT")
    void searchCandidates_whenStudentRole_shouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/partner/candidates"))
                .andExpect(status().isForbidden());
    }
}