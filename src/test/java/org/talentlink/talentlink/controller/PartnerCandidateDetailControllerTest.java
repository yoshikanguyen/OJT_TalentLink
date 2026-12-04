package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import org.talentlink.talentlink.dto.PublicCandidateProfileDto;
import org.talentlink.talentlink.service.ProfileViewService;

import java.security.Principal;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PartnerCandidateDetailControllerTest {

    @Mock
    private ProfileViewService profileViewService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PartnerCandidateDetailController controller = new PartnerCandidateDetailController(profileViewService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void viewCandidateDetail_whenPublic_shouldRenderDetailViewWithBackUrl() throws Exception {
        PublicCandidateProfileDto dto = PublicCandidateProfileDto.builder()
                .profileId(10L)
                .fullName("Trần Minh")
                .desiredPosition("Backend Java")
                .build();

        Principal principal = () -> "partner@company.vn";
        when(profileViewService.viewPublicCandidateProfile(10L, "partner@company.vn")).thenReturn(dto);

        mockMvc.perform(get("/partner/candidates/10")
                        .param("returnUrl", "/partner/candidates?keyword=Java")
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/candidate-detail"))
                .andExpect(model().attribute("candidate", dto))
                .andExpect(model().attribute("backUrl", "/partner/candidates?keyword=Java"));
    }

    @Test
    void viewCandidateDetail_whenNotPublic_shouldReturn404() throws Exception {
        Principal principal = () -> "partner@company.vn";
        when(profileViewService.viewPublicCandidateProfile(11L, "partner@company.vn"))
                .thenThrow(new ResponseStatusException(HttpStatus.NOT_FOUND, "Hồ sơ không công khai"));

        mockMvc.perform(get("/partner/candidates/11")
                        .principal(principal))
                .andExpect(status().isNotFound());
    }
}