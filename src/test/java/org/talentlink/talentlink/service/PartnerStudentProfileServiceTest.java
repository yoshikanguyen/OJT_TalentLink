package org.talentlink.talentlink.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.talentlink.talentlink.entity.Education;
import org.talentlink.talentlink.entity.StudentCertificate;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.StudentProject;
import org.talentlink.talentlink.entity.StudentSkill;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.StudentProfileRepository;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PartnerStudentProfileServiceTest {

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @Mock
    private EducationService educationService;

    @Mock
    private StudentSkillService studentSkillService;

    @Mock
    private StudentProjectService studentProjectService;

    @Mock
    private StudentCertificateService studentCertificateService;

    @InjectMocks
    private PartnerStudentProfileService partnerStudentProfileService;

    private StudentProfile buildProfile(Long id, String privacyStatus, boolean active) {
        User user = new User();
        user.setId(id * 10);
        user.setEmail("student" + id + "@example.com");
        user.setFullName("Student " + id);
        user.setIsActive(active);

        StudentProfile profile = new StudentProfile();
        profile.setId(id);
        profile.setUser(user);
        profile.setPrivacyStatus(privacyStatus);
        return profile;
    }

    @Test
    void getPublicStudentProfiles_shouldReturnListFromRepository() {
        List<StudentProfile> expected = List.of(buildProfile(1L, "PUBLIC", true));
        when(studentProfileRepository.findAllPublicActiveWithUser()).thenReturn(expected);

        List<StudentProfile> actual = partnerStudentProfileService.getPublicStudentProfiles();

        assertEquals(1, actual.size());
        assertEquals(1L, actual.get(0).getId());
        verify(studentProfileRepository).findAllPublicActiveWithUser();
    }

    @Test
    void getPublicStudentProfileDetail_whenPublicAndActive_shouldAggregateAllSections() {
        StudentProfile profile = buildProfile(5L, "PUBLIC", true);
        List<Education> educations = List.of(new Education());
        Map<String, List<StudentSkill>> groupedSkills = Map.of("Backend", List.of(new StudentSkill()));
        List<StudentProject> projects = List.of(new StudentProject());
        List<StudentCertificate> certificates = List.of(new StudentCertificate());

        when(studentProfileRepository.findByIdWithUser(5L)).thenReturn(Optional.of(profile));
        when(educationService.getEducationsForUser("student5@example.com")).thenReturn(educations);
        when(studentSkillService.findGroupedByCategory(5L)).thenReturn(groupedSkills);
        when(studentProjectService.getProjectsByStudentId(5L)).thenReturn(projects);
        when(studentCertificateService.getCertificatesByStudentProfileId(5L)).thenReturn(certificates);

        PartnerStudentProfileService.StudentProfileDetail detail =
                partnerStudentProfileService.getPublicStudentProfileDetail(5L);

        assertEquals(5L, detail.profile().getId());
        assertEquals("student5@example.com", detail.studentUser().getEmail());
        assertEquals(1, detail.educations().size());
        assertTrue(detail.groupedSkills().containsKey("Backend"));
        assertEquals(1, detail.projects().size());
        assertEquals(1, detail.certificates().size());
    }

    @Test
    void getPublicStudentProfileDetail_whenPrivate_shouldThrowAccessDenied() {
        StudentProfile profile = buildProfile(7L, "PRIVATE", true);
        when(studentProfileRepository.findByIdWithUser(7L)).thenReturn(Optional.of(profile));

        assertThrows(AccessDeniedException.class,
                () -> partnerStudentProfileService.getPublicStudentProfileDetail(7L));

        verifyNoInteractions(educationService, studentSkillService, studentProjectService, studentCertificateService);
    }

    @Test
    void getPublicStudentProfileDetail_whenUserInactive_shouldThrowAccessDenied() {
        StudentProfile profile = buildProfile(8L, "PUBLIC", false);
        when(studentProfileRepository.findByIdWithUser(8L)).thenReturn(Optional.of(profile));

        assertThrows(AccessDeniedException.class,
                () -> partnerStudentProfileService.getPublicStudentProfileDetail(8L));

        verifyNoInteractions(educationService, studentSkillService, studentProjectService, studentCertificateService);
    }

    @Test
    void getPublicStudentProfileDetail_whenNotFound_shouldThrowIllegalArgumentException() {
        when(studentProfileRepository.findByIdWithUser(99L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> partnerStudentProfileService.getPublicStudentProfileDetail(99L));
    }
}