package org.talentlink.talentlink.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.talentlink.talentlink.dto.PublicCandidateProfileDto;
import org.talentlink.talentlink.entity.ProfileView;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.*;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProfileViewServiceTest {

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @Mock
    private ProfileViewRepository profileViewRepository;

    @Mock
    private ProfileService profileService;

    @Mock
    private StudentSkillRepository studentSkillRepository;

    @Mock
    private EducationRepository educationRepository;

    @Mock
    private StudentProjectRepository studentProjectRepository;

    @Mock
    private StudentCertificateRepository studentCertificateRepository;

    private ProfileViewService profileViewService;

    @BeforeEach
    void setUp() {
        profileViewService = new ProfileViewService(
                studentProfileRepository,
                profileViewRepository,
                profileService,
                studentSkillRepository,
                educationRepository,
                studentProjectRepository,
                studentCertificateRepository
        );
    }

    @Test
    void viewPublicCandidateProfile_whenPublic_shouldRecordProfileViewAndHideEmailAndPhone() {
        User studentUser = new User();
        studentUser.setId(100L);
        studentUser.setEmail("student@example.com");
        studentUser.setPhone("0909123456");
        studentUser.setFullName("Trần Minh");
        studentUser.setDateOfBirth(LocalDate.of(2002, 8, 20));
        studentUser.setAvatarUrl("/uploads/avatars/minh.png");
        studentUser.setDesiredPosition("Backend Java");
        studentUser.setDesiredLocation("Hồ Chí Minh");
        studentUser.setBio("Quan tâm Spring Boot và BrSE");

        StudentProfile publicProfile = new StudentProfile();
        publicProfile.setId(10L);
        publicProfile.setUser(studentUser);
        publicProfile.setPrivacyStatus("PUBLIC");

        User partnerUser = new User();
        partnerUser.setId(200L);
        partnerUser.setEmail("partner@company.vn");
        partnerUser.setFullName("Đối tác Test");

        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(publicProfile));
        when(profileService.getCurrentUserByEmail("partner@company.vn")).thenReturn(partnerUser);
        when(studentSkillRepository.findAllById_StudentIdOrderBySkill_NameAsc(10L)).thenReturn(Collections.emptyList());
        when(educationRepository.findByUserIdOrderByStartDateDescIdDesc(100L)).thenReturn(Collections.emptyList());
        when(studentProjectRepository.findAllByStudentIdOrderByIdDesc(10L)).thenReturn(Collections.emptyList());
        when(studentCertificateRepository.findAllByStudentProfileIdOrderByIssueDateDescIdDesc(10L)).thenReturn(Collections.emptyList());
        when(profileViewRepository.save(any(ProfileView.class))).thenAnswer(invocation -> invocation.getArgument(0));

        PublicCandidateProfileDto dto = profileViewService.viewPublicCandidateProfile(10L, "partner@company.vn");

        assertNotNull(dto);
        assertEquals(10L, dto.getProfileId());
        assertEquals("Trần Minh", dto.getFullName());
        assertEquals("Backend Java", dto.getDesiredPosition());
        assertEquals("Hồ Chí Minh", dto.getDesiredLocation());

        // Đảm bảo DTO không có field email hay phone
        Set<String> dtoFieldNames = Arrays.stream(PublicCandidateProfileDto.class.getDeclaredFields())
                .map(Field::getName)
                .collect(Collectors.toSet());
        assertFalse(dtoFieldNames.contains("email"));
        assertFalse(dtoFieldNames.contains("phone"));

        ArgumentCaptor<ProfileView> viewCaptor = ArgumentCaptor.forClass(ProfileView.class);
        verify(profileViewRepository).save(viewCaptor.capture());
        ProfileView savedView = viewCaptor.getValue();
        assertEquals(10L, savedView.getStudentProfile().getId());
        assertEquals(200L, savedView.getPartnerUser().getId());
        assertNotNull(savedView.getViewedAt());
    }

    @Test
    void viewPublicCandidateProfile_whenNotPublic_shouldThrow404AndNotSaveProfileView() {
        StudentProfile privateProfile = new StudentProfile();
        privateProfile.setId(11L);
        privateProfile.setPrivacyStatus("PRIVATE");

        when(studentProfileRepository.findById(11L)).thenReturn(Optional.of(privateProfile));

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> profileViewService.viewPublicCandidateProfile(11L, "partner@company.vn")
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(profileViewRepository, never()).save(any(ProfileView.class));
    }

    @Test
    void viewPublicCandidateProfile_whenProfileNotFound_shouldThrow404() {
        when(studentProfileRepository.findById(999L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> profileViewService.viewPublicCandidateProfile(999L, "partner@company.vn")
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(profileViewRepository, never()).save(any(ProfileView.class));
    }

    @Test
    void getProfileViewCountForStudent_shouldReturnCountForStudentProfile() {
        User studentUser = new User();
        studentUser.setId(50L);
        studentUser.setEmail("sv@example.com");

        StudentProfile profile = new StudentProfile();
        profile.setId(5L);
        profile.setUser(studentUser);

        when(profileService.getCurrentUserByEmail("sv@example.com")).thenReturn(studentUser);
        when(studentProfileRepository.findByUser_Id(50L)).thenReturn(Optional.of(profile));
        when(profileViewRepository.countByStudentProfile_Id(5L)).thenReturn(7L);

        long count = profileViewService.getProfileViewCountForStudent("sv@example.com");

        assertEquals(7L, count);
    }

    @Test
    void getProfileViewCountForStudent_whenNoProfile_shouldReturnZero() {
        User studentUser = new User();
        studentUser.setId(51L);
        studentUser.setEmail("sv2@example.com");

        when(profileService.getCurrentUserByEmail("sv2@example.com")).thenReturn(studentUser);
        when(studentProfileRepository.findByUser_Id(51L)).thenReturn(Optional.empty());

        long count = profileViewService.getProfileViewCountForStudent("sv2@example.com");

        assertEquals(0L, count);
        verify(profileViewRepository, never()).countByStudentProfile_Id(any());
    }
}