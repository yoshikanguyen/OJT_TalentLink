package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.talentlink.talentlink.dto.CreatePartnerRequestForm;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.entity.enums.RequestMode;
import org.talentlink.talentlink.entity.enums.RequestStatus;
import org.talentlink.talentlink.exception.DuplicateActiveRequestException;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.PartnerRequestService;
import org.talentlink.talentlink.service.NotificationService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(PartnerRequestController.class)
@AutoConfigureMockMvc
class PartnerRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PartnerRequestService partnerRequestService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private NotificationService notificationService;

    private User partnerUser;

    @BeforeEach
    void setUp() {
        partnerUser = new User();
        partnerUser.setId(10L);
        partnerUser.setEmail("partner@talentlink.org");
    }

    @Test
    @WithMockUser(username = "partner@talentlink.org", roles = "PARTNER")
    @DisplayName("Gửi yêu cầu hợp lệ -> redirect về /partner/requests kèm thông báo thành công")
    void createRequest_ValidInput_RedirectsToRequests() throws Exception {
        LocalDateTime futureTime = LocalDateTime.now().plusDays(2).withSecond(0).withNano(0);
        when(userRepository.findByEmailIgnoreCase("partner@talentlink.org"))
                .thenReturn(Optional.of(partnerUser));
        when(partnerRequestService.createRequest(eq(10L), eq(25L), any(CreatePartnerRequestForm.class)))
                .thenReturn(new PartnerRequest());

        mockMvc.perform(post("/partner/candidates/25/requests")
                        .with(csrf())
                        .param("position", "Backend Java Intern")
                        .param("mode", "ONLINE")
                        .param("proposedAt", futureTime.toString().substring(0, 16))
                        .param("note", "Phỏng vấn online"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/requests"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(partnerRequestService).createRequest(eq(10L), eq(25L), any(CreatePartnerRequestForm.class));
    }

    @Test
    @WithMockUser(username = "partner@talentlink.org", roles = "PARTNER")
    @DisplayName("Thiếu vị trí -> báo lỗi validation và mở lại popup trên trang chi tiết ứng viên")
    void createRequest_InvalidForm_RedirectsBackAndOpensPopup() throws Exception {
        mockMvc.perform(post("/partner/candidates/25/requests")
                        .with(csrf())
                        .param("position", "")
                        .param("mode", "ONLINE")
                        .param("proposedAt", "2027-01-10T10:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/candidates/25"))
                .andExpect(flash().attribute("openRequestModal", true))
                .andExpect(flash().attributeExists("org.springframework.validation.BindingResult.requestForm"));

        verify(partnerRequestService, never()).createRequest(any(), any(), any());
    }

    @Test
    @WithMockUser(username = "partner@talentlink.org", roles = "PARTNER")
    @DisplayName("Đã có yêu cầu đang xử lý -> bắt DuplicateActiveRequestException và mở lại popup với lỗi")
    void createRequest_DuplicateActiveRequest_RedirectsBackWithError() throws Exception {
        when(userRepository.findByEmailIgnoreCase("partner@talentlink.org"))
                .thenReturn(Optional.of(partnerUser));
        when(partnerRequestService.createRequest(eq(10L), eq(25L), any(CreatePartnerRequestForm.class)))
                .thenThrow(new DuplicateActiveRequestException("Bạn đã có yêu cầu đang xử lý cho ứng viên này."));

        mockMvc.perform(post("/partner/candidates/25/requests")
                        .with(csrf())
                        .param("position", "Backend Java Intern")
                        .param("mode", "OFFLINE")
                        .param("proposedAt", "2027-01-10T14:30")
                        .param("note", "Gặp trực tiếp"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/candidates/25"))
                .andExpect(flash().attribute("openRequestModal", true))
                .andExpect(flash().attribute("requestErrorMessage", "Bạn đã có yêu cầu đang xử lý cho ứng viên này."));
    }

    @Test
    @WithMockUser(username = "partner@talentlink.org", roles = "PARTNER")
    @DisplayName("Xem danh sách yêu cầu của đối tác -> render view partner/requests")
    void listRequests_ReturnsRequestsViewWithPage() throws Exception {
        User studentUser = new User();
        studentUser.setId(26L);
        studentUser.setFullName("Nguyễn Văn A");

        StudentProfile studentProfile = new StudentProfile();
        studentProfile.setId(25L);
        studentProfile.setUser(studentUser);

        PartnerRequest item = PartnerRequest.builder()
                .id(1L)
                .partnerUser(partnerUser)
                .studentProfile(studentProfile)
                .position("Java Developer")
                .mode(RequestMode.ONLINE)
                .proposedAt(LocalDateTime.of(2027, 1, 15, 9, 0))
                .note("Phỏng vấn online")
                .status(RequestStatus.PENDING)
                .createdAt(LocalDateTime.of(2026, 12, 4, 19, 0))
                .build();

        Page<PartnerRequest> page = new PageImpl<>(List.of(item));
        when(userRepository.findByEmailIgnoreCase("partner@talentlink.org"))
                .thenReturn(Optional.of(partnerUser));
        when(partnerRequestService.getPartnerRequests(eq(10L), isNull(), any(Pageable.class)))
                .thenReturn(page);

        mockMvc.perform(get("/partner/requests"))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/requests"))
                .andExpect(model().attributeExists("requestPage", "statuses"));
    }
}