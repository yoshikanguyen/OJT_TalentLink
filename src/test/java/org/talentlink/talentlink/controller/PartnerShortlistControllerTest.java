package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.talentlink.talentlink.entity.PartnerShortlist;
import org.talentlink.talentlink.service.PartnerShortlistService;

import java.security.Principal;
import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class PartnerShortlistControllerTest {

    @Mock
    private PartnerShortlistService partnerShortlistService;

    private MockMvc mockMvc;
    private Principal principal;

    @BeforeEach
    void setUp() {
        PartnerShortlistController controller = new PartnerShortlistController(partnerShortlistService);
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
        principal = () -> "partner@company.vn";
    }

    @Test
    void addShortlist_whenDuplicateNeedsConfirm_shouldFlashConfirmPayloadAndRedirectBack() throws Exception {
        PartnerShortlistService.ShortlistAddResult confirmResult =
                PartnerShortlistService.ShortlistAddResult.confirmationNeeded(
                        10L, "Ghi chú cũ", "Ghi chú mới"
                );

        when(partnerShortlistService.addOrResolveDuplicate(10L, "Ghi chú mới", null, "partner@company.vn"))
                .thenReturn(confirmResult);

        mockMvc.perform(post("/partner/shortlist/add")
                        .param("studentProfileId", "10")
                        .param("note", "Ghi chú mới")
                        .param("redirectUrl", "/partner/candidates/10")
                        .principal(principal))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/candidates/10"))
                .andExpect(flash().attribute("shortlistConfirmRequired", true))
                .andExpect(flash().attribute("confirmStudentProfileId", 10L))
                .andExpect(flash().attribute("existingNote", "Ghi chú cũ"))
                .andExpect(flash().attribute("incomingNote", "Ghi chú mới"));
    }

    @Test
    void addShortlist_whenConfirmedUpdate_shouldRedirectWithSuccessFlash() throws Exception {
        PartnerShortlist updated = new PartnerShortlist();
        updated.setNote("Ghi chú mới");

        when(partnerShortlistService.addOrResolveDuplicate(10L, "Ghi chú mới", true, "partner@company.vn"))
                .thenReturn(PartnerShortlistService.ShortlistAddResult.saved(updated));

        mockMvc.perform(post("/partner/shortlist/add")
                        .param("studentProfileId", "10")
                        .param("note", "Ghi chú mới")
                        .param("updateExistingNote", "true")
                        .param("redirectUrl", "/partner/candidates")
                        .principal(principal))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/candidates"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    void viewShortlist_shouldRenderPagedShortlistView() throws Exception {
        Page<PartnerShortlist> page = new PageImpl<>(List.of(new PartnerShortlist()));
        when(partnerShortlistService.getMyShortlist("partner@company.vn", 0, 10)).thenReturn(page);

        mockMvc.perform(get("/partner/shortlist")
                        .principal(principal))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/shortlist"))
                .andExpect(model().attributeExists("shortlistPage", "items"));

        verify(partnerShortlistService).getMyShortlist("partner@company.vn", 0, 10);
    }
}