package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.talentlink.talentlink.config.SecurityConfig;
import org.talentlink.talentlink.dto.AdminDashboardStatsDto;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.security.CustomUserDetailsService;
import org.talentlink.talentlink.service.AdminDashboardService;
import org.talentlink.talentlink.service.NotificationService;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(AdminDashboardController.class)
@Import(SecurityConfig.class)
class AdminDashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AdminDashboardService adminDashboardService;

    @MockitoBean
    private NotificationService notificationService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @MockitoBean
    private AuthenticationSuccessHandler roleBasedAuthenticationSuccessHandler;

    @Test
    @WithMockUser(roles = "ADMIN")
    void dashboard_whenAdmin_shouldRenderDashboardWithStats() throws Exception {
        AdminDashboardStatsDto mockStats = new AdminDashboardStatsDto(
                List.of(),
                List.of(),
                List.of(),
                List.of()
        );
        when(adminDashboardService.getDashboardStats()).thenReturn(mockStats);

        mockMvc.perform(get("/admin"))
                .andExpect(status().isOk())
                .andExpect(view().name("admin/dashboard"))
                .andExpect(model().attributeExists("stats"));

        verify(adminDashboardService).getDashboardStats();
    }

    @Test
    @WithMockUser(roles = "STUDENT")
    void dashboard_whenNotAdmin_shouldBeForbidden() throws Exception {
        mockMvc.perform(get("/admin"))
                .andExpect(status().isForbidden());
    }
}