package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.talentlink.talentlink.config.SecurityConfig;
import org.talentlink.talentlink.entity.StudentProject;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.security.CustomUserDetailsService;
import org.talentlink.talentlink.service.NotificationService;
import org.talentlink.talentlink.service.PartnerStudentProfileService;
import org.talentlink.talentlink.service.ProfileService;
import org.talentlink.talentlink.service.StudentCertificateService;
import org.talentlink.talentlink.service.StudentProjectService;

import java.util.List;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {StudentProjectController.class, PartnerStudentController.class})
@Import(SecurityConfig.class)
class SecurityChecklistControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentProjectService studentProjectService;

    @MockitoBean
    private ProfileService profileService;

    @MockitoBean
    private PartnerStudentProfileService partnerStudentProfileService;

    @MockitoBean
    private StudentCertificateService studentCertificateService;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private AuthenticationSuccessHandler roleBasedAuthenticationSuccessHandler;

    // 1. IDOR: Sinh viên A cố tình xóa dự án ID 99 không thuộc quyền sở hữu của mình
    @Test
    @WithMockUser(username = "studentA@example.com", roles = "STUDENT")
    void deleteProject_whenNotOwner_shouldBlockAndRedirectWithError() throws Exception {
        when(profileService.resolveStudentProfileIdByEmail("studentA@example.com")).thenReturn(1L);
        doThrow(new IllegalArgumentException("Không tìm thấy dự án hoặc bạn không có quyền xoá."))
                .when(studentProjectService).deleteProject(99L, 1L);

        mockMvc.perform(post("/student/my-projects/99/delete")
                        .with(csrf()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/my-projects"))
                .andExpect(flash().attributeExists("errorMessage"));

        verify(studentProjectService).deleteProject(99L, 1L);
    }

    // 1b. IDOR: Đối tác truy cập file chứng chỉ không được phép xem
    @Test
    @WithMockUser(username = "partner@example.com", roles = "PARTNER")
    void viewCertificateFile_whenAccessDenied_shouldBeForbidden() throws Exception {
        when(studentCertificateService.getCertificateFileForViewer(eq(50L), any()))
                .thenThrow(new AccessDeniedException("Forbidden"));

        mockMvc.perform(get("/partner/certificates/50/file"))
                .andExpect(status().isForbidden());
    }

    // 2. Thiếu CSRF: POST tạo dự án không có token CSRF phải trả 403
    @Test
    @WithMockUser(username = "student@example.com", roles = "STUDENT")
    void createProject_withoutCsrf_shouldReturnForbidden() throws Exception {
        mockMvc.perform(post("/student/my-projects")
                        .param("projectName", "TalentLink"))
                .andExpect(status().isForbidden());

        verify(studentProjectService, never()).createProject(any(), any());
    }

    // 4. Lộ thông tin liên hệ / hồ sơ riêng tư khi xem chi tiết sinh viên phía Partner
    @Test
    @WithMockUser(username = "partner@example.com", roles = "PARTNER")
    void viewStudentProfile_whenPrivateOrNotFound_shouldRedirectWithoutExposingDetail() throws Exception {
        when(partnerStudentProfileService.getPublicStudentProfileDetail(2L))
                .thenThrow(new AccessDeniedException("Hồ sơ đang ở chế độ riêng tư"));

        mockMvc.perform(get("/partner/students/2"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/students"))
                .andExpect(flash().attributeExists("errorMessage"));
    }

    // 5. XSS: Nội dung người dùng nhập chứa <script> phải được escape khi render qua th:text
    @Test
    @WithMockUser(username = "student@example.com", roles = "STUDENT")
    void listProjects_whenProjectNameHasScriptTag_shouldEscapeHtml() throws Exception {
        String xssPayload = "<script>alert('xss')</script>";
        StudentProject project = StudentProject.builder()
                .id(1L)
                .projectName(xssPayload)
                .roleName("Developer")
                .technologies("Java")
                .build();

        when(profileService.resolveStudentProfileIdByEmail("student@example.com")).thenReturn(1L);
        when(studentProjectService.getProjectsByStudentId(1L)).thenReturn(List.of(project));

        mockMvc.perform(get("/student/my-projects"))
                .andExpect(status().isOk())
                .andExpect(content().string(not(containsString(xssPayload))))
                .andExpect(content().string(containsString("&lt;script&gt;alert(&#39;xss&#39;)&lt;/script&gt;")));
    }
}