package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.data.domain.Page;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.talentlink.talentlink.entity.Notification;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.exception.DuplicateActiveRequestException;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.NotificationService;
import org.talentlink.talentlink.service.PartnerRequestService;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@SpringBootTest
@AutoConfigureMockMvc
class PartnerRequestAndNotificationControllerMockMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PartnerRequestService partnerRequestService;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setupUser() {
        User partner = new User();
        partner.setId(10L);
        partner.setEmail("partner@talentlink.local");
        when(userRepository.findByEmailIgnoreCase("partner@talentlink.local"))
                .thenReturn(Optional.of(partner));

        User student = new User();
        student.setId(20L);
        student.setEmail("student@talentlink.local");
        when(userRepository.findByEmailIgnoreCase("student@talentlink.local"))
                .thenReturn(Optional.of(student));
    }

    @Test
    @DisplayName("Partner xem danh sách yêu cầu trả về view partner/requests")
    @WithMockUser(username = "partner@talentlink.local", roles = "PARTNER")
    void listRequests_whenPartner_shouldReturnPartnerRequestsView() throws Exception {
        when(partnerRequestService.getPartnerRequests(eq(10L), any(), any())).thenReturn(Page.empty());

        mockMvc.perform(get("/partner/requests"))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/requests"));
    }

    @Test
    @DisplayName("Student truy cập /partner/requests bị từ chối quyền (403)")
    @WithMockUser(username = "student@talentlink.local", roles = "STUDENT")
    void listRequests_whenStudent_shouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/partner/requests"))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("Tạo yêu cầu trùng yêu cầu đang xử lý redirect kèm flash error")
    @WithMockUser(username = "partner@talentlink.local", roles = "PARTNER")
    void createRequest_whenDuplicateActiveRequest_shouldRedirectWithFlashError() throws Exception {
        when(partnerRequestService.createRequest(eq(10L), eq(25L), any()))
                .thenThrow(new DuplicateActiveRequestException("Bạn đã có yêu cầu đang xử lý cho ứng viên này."));

        mockMvc.perform(post("/partner/candidates/25/requests")
                        .with(csrf())
                        .param("position", "Backend Java Intern")
                        .param("mode", "ONLINE")
                        .param("proposedAt", "2027-05-01T10:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/candidates/25"))
                .andExpect(flash().attributeExists("requestErrorMessage"));
    }

    @Test
    @DisplayName("Mở thông báo hợp lệ đánh dấu đã đọc và redirect đúng targetUrl")
    @WithMockUser(username = "student@talentlink.local", roles = "STUDENT")
    void openNotification_whenValidTarget_shouldRedirectToTargetUrl() throws Exception {
        Notification notification = Notification.builder()
                .id(1L)
                .targetUrl("/student/my-requests")
                .isRead(false)
                .build();

        when(notificationService.markAsReadAndGetTarget(1L, 20L)).thenReturn(notification);

        mockMvc.perform(post("/notifications/1/open").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/my-requests"));
    }

    @Test
    @DisplayName("Mở thông báo không tồn tại hoặc không thuộc user redirect về /notifications kèm lỗi")
    @WithMockUser(username = "student@talentlink.local", roles = "STUDENT")
    void openNotification_whenNotFoundOrNotOwner_shouldRedirectWithErrorMessage() throws Exception {
        when(notificationService.markAsReadAndGetTarget(99L, 20L))
                .thenThrow(new IllegalArgumentException("Không tìm thấy thông báo."));

        mockMvc.perform(post("/notifications/99/open").with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/notifications"))
                .andExpect(flash().attributeExists("errorMessage"));
    }
}