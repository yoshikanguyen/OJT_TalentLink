package org.talentlink.talentlink.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.support.WebDataBinderFactory;
import org.springframework.web.context.request.NativeWebRequest;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.method.support.ModelAndViewContainer;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.StudentProfileRepository;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.service.PartnerRequestService;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@ExtendWith(MockitoExtension.class)
class StudentRequestControllerTest {

    private MockMvc mockMvc;

    @Mock
    private PartnerRequestService partnerRequestService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @Mock
    private UserDetails userDetails;

    @InjectMocks
    private StudentRequestController controller;

    @BeforeEach
    void setUp() {
        HandlerMethodArgumentResolver userDetailsResolver = new HandlerMethodArgumentResolver() {
            @Override
            public boolean supportsParameter(MethodParameter parameter) {
                return UserDetails.class.isAssignableFrom(parameter.getParameterType());
            }

            @Override
            public Object resolveArgument(
                    MethodParameter parameter,
                    ModelAndViewContainer mavContainer,
                    NativeWebRequest webRequest,
                    WebDataBinderFactory binderFactory
            ) {
                return userDetails;
            }
        };

        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setCustomArgumentResolvers(
                        new PageableHandlerMethodArgumentResolver(),
                        userDetailsResolver
                )
                .build();

        User studentUser = new User();
        studentUser.setId(20L);
        studentUser.setEmail("student@test.com");

        StudentProfile profile = new StudentProfile();
        profile.setId(100L);
        profile.setUser(studentUser);

        lenient().when(userDetails.getUsername()).thenReturn("student@test.com");
        lenient().when(userRepository.findByEmailIgnoreCase("student@test.com"))
                .thenReturn(Optional.of(studentUser));
        // Đổi findByUserId thành method thực tế trong StudentProfileRepository (ví dụ findByUser_Id)
        lenient().when(studentProfileRepository.findByUser_Id(20L))
                .thenReturn(Optional.of(profile));
    }

    @Test
    void listRequests_shouldReturnStudentMyRequestsView() throws Exception {
        when(partnerRequestService.getStudentRequests(eq(100L), eq(null), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(PartnerRequest.builder().id(500L).build())));

        mockMvc.perform(get("/student/my-requests"))
                .andExpect(status().isOk())
                .andExpect(view().name("student/my-requests"))
                .andExpect(model().attributeExists("requestPage", "statuses"));
    }

    @Test
    void acceptRequest_shouldRedirectWithSuccessFlash() throws Exception {
        LocalDateTime confirmed = LocalDateTime.of(2026, 12, 10, 14, 30);

        mockMvc.perform(post("/student/my-requests/500/accept")
                        .param("confirmedProposedAt", "2026-12-10T14:30:00"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/my-requests"))
                .andExpect(flash().attributeExists("successMessage"));

        verify(partnerRequestService).acceptByStudent(500L, 100L, confirmed);
    }

    @Test
    void rejectRequest_whenBlankReason_shouldRedirectWithErrorFlash() throws Exception {
        doThrow(new IllegalArgumentException("Vui lòng nhập lý do từ chối."))
                .when(partnerRequestService).rejectByStudent(500L, 100L, "   ");

        mockMvc.perform(post("/student/my-requests/500/reject")
                        .param("rejectionReason", "   "))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/student/my-requests"))
                .andExpect(flash().attributeExists("errorMessage"));
    }
}