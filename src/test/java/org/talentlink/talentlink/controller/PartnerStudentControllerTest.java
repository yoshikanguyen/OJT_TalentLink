package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.NotificationService;
import org.springframework.test.web.servlet.MockMvc;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.service.PartnerStudentProfileService;
import org.talentlink.talentlink.service.StudentCertificateService;

import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PartnerStudentController.class)
@AutoConfigureMockMvc(addFilters = false)
class PartnerStudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PartnerStudentProfileService partnerStudentProfileService;

    @MockitoBean
    private StudentCertificateService studentCertificateService;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private UserRepository userRepository;

    @Test
    void listPublicStudents_shouldRenderPartnerStudentsView() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFullName("Nguyen Van A");
        user.setEmail("a@example.com");
        user.setIsActive(true);

        StudentProfile profile = new StudentProfile();
        profile.setId(10L);
        profile.setPrivacyStatus("PUBLIC");
        profile.setUser(user);

        when(partnerStudentProfileService.getPublicStudentProfiles()).thenReturn(List.of(profile));

        mockMvc.perform(get("/partner/students"))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/students"))
                .andExpect(model().attributeExists("students"));
    }

    @Test
    void viewStudentProfile_whenPublic_shouldRenderDetailView() throws Exception {
        User user = new User();
        user.setId(1L);
        user.setFullName("Nguyen Van A");
        user.setEmail("a@example.com");
        user.setIsActive(true);

        StudentProfile profile = new StudentProfile();
        profile.setId(10L);
        profile.setPrivacyStatus("PUBLIC");
        profile.setUser(user);

        var detail = new PartnerStudentProfileService.StudentProfileDetail(
                profile,
                user,
                List.of(),
                Map.of(),
                List.of(),
                List.of()
        );

        when(partnerStudentProfileService.getPublicStudentProfileDetail(10L)).thenReturn(detail);

        mockMvc.perform(get("/partner/students/10"))
                .andExpect(status().isOk())
                .andExpect(view().name("partner/student-detail"))
                .andExpect(model().attributeExists("profile", "studentUser", "educations", "groupedSkills", "projects", "certificates"));
    }

    @Test
    void viewStudentProfile_whenPrivate_shouldRedirectWithErrorMessage() throws Exception {
        when(partnerStudentProfileService.getPublicStudentProfileDetail(20L))
                .thenThrow(new org.springframework.security.access.AccessDeniedException("Hồ sơ sinh viên đang ở chế độ riêng tư (PRIVATE)."));

        mockMvc.perform(get("/partner/students/20"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/partner/students"))
                .andExpect(flash().attributeExists("errorMessage"));
    }
}