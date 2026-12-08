package org.talentlink.talentlink.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.talentlink.talentlink.entity.ProfileReviewLog;
import org.talentlink.talentlink.entity.ProfileReviewLog.ReviewDecision;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.repository.ProfileReviewLogRepository;
import org.talentlink.talentlink.repository.StudentProfileRepository;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AdminReviewServiceTest {

    @Mock
    private StudentProfileRepository studentProfileRepository;

    @Mock
    private ProfileReviewLogRepository profileReviewLogRepository;

    @Mock
    private ProfileService profileService;

    private StudentProfileStatusService studentProfileStatusService;
    private AdminReviewService adminReviewService;

    @BeforeEach
    void setUp() {
        studentProfileStatusService = new StudentProfileStatusService();
        adminReviewService = new AdminReviewService(
                studentProfileRepository,
                profileReviewLogRepository,
                studentProfileStatusService,
                profileService
        );
    }

    @Test
    void getPendingReviews_shouldClampPageAndSizeAndReturnPage() {
        StudentProfile p1 = new StudentProfile();
        p1.setId(1L);
        p1.setPrivacyStatus("PENDING_REVIEW");

        Page<StudentProfile> expectedPage = new PageImpl<>(List.of(p1));
        when(studentProfileRepository.findByPrivacyStatusIgnoreCase(eq("PENDING_REVIEW"), any(Pageable.class)))
                .thenReturn(expectedPage);

        Page<StudentProfile> result = adminReviewService.getPendingReviews(-1, 100);

        assertEquals(1, result.getContent().size());
        ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
        verify(studentProfileRepository).findByPrivacyStatusIgnoreCase(eq("PENDING_REVIEW"), pageableCaptor.capture());
        assertEquals(0, pageableCaptor.getValue().getPageNumber());
        assertEquals(50, pageableCaptor.getValue().getPageSize());
    }

    @Test
    void approveProfile_whenPendingReview_shouldUpdateToPublicAndSaveApprovedLog() {
        User admin = new User();
        admin.setId(99L);
        admin.setEmail("admin@talentlink.org");

        StudentProfile profile = new StudentProfile();
        profile.setId(10L);
        profile.setPrivacyStatus("PENDING_REVIEW");

        when(profileService.getCurrentUserByEmail("admin@talentlink.org")).thenReturn(admin);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(profile));

        adminReviewService.approveProfile(10L, "admin@talentlink.org");

        assertEquals("PUBLIC", profile.getPrivacyStatus());
        verify(studentProfileRepository).save(profile);

        ArgumentCaptor<ProfileReviewLog> logCaptor = ArgumentCaptor.forClass(ProfileReviewLog.class);
        verify(profileReviewLogRepository).save(logCaptor.capture());
        ProfileReviewLog savedLog = logCaptor.getValue();
        assertEquals(profile, savedLog.getStudentProfile());
        assertEquals(admin, savedLog.getReviewer());
        assertEquals(ReviewDecision.APPROVED, savedLog.getDecision());
        assertNull(savedLog.getReason());
    }

    @Test
    void rejectProfile_whenReasonProvidedAndPendingReview_shouldUpdateToRejectedAndSaveTrimmedReason() {
        User admin = new User();
        admin.setId(99L);
        admin.setEmail("admin@talentlink.org");

        StudentProfile profile = new StudentProfile();
        profile.setId(10L);
        profile.setPrivacyStatus("PENDING_REVIEW");

        when(profileService.getCurrentUserByEmail("admin@talentlink.org")).thenReturn(admin);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(profile));

        adminReviewService.rejectProfile(10L, "admin@talentlink.org", "  Thiếu mô tả dự án cụ thể  ");

        assertEquals("REJECTED", profile.getPrivacyStatus());
        verify(studentProfileRepository).save(profile);

        ArgumentCaptor<ProfileReviewLog> logCaptor = ArgumentCaptor.forClass(ProfileReviewLog.class);
        verify(profileReviewLogRepository).save(logCaptor.capture());
        ProfileReviewLog savedLog = logCaptor.getValue();
        assertEquals(ReviewDecision.REJECTED, savedLog.getDecision());
        assertEquals("Thiếu mô tả dự án cụ thể", savedLog.getReason());
        assertEquals(admin, savedLog.getReviewer());
        assertEquals(profile, savedLog.getStudentProfile());
    }

    @Test
    void rejectProfile_whenReasonBlank_shouldThrowAndNotSave() {
        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> adminReviewService.rejectProfile(10L, "admin@talentlink.org", "   ")
        );

        assertTrue(ex.getMessage().contains("lý do"));
        verify(studentProfileRepository, never()).save(any());
        verify(profileReviewLogRepository, never()).save(any());
    }

    @Test
    void rejectProfile_whenNotPendingReview_shouldThrowIllegalStateException() {
        User admin = new User();
        admin.setId(99L);
        admin.setEmail("admin@talentlink.org");

        StudentProfile profile = new StudentProfile();
        profile.setId(10L);
        profile.setPrivacyStatus("PRIVATE");

        when(profileService.getCurrentUserByEmail("admin@talentlink.org")).thenReturn(admin);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(profile));

        assertThrows(
                IllegalStateException.class,
                () -> adminReviewService.rejectProfile(10L, "admin@talentlink.org", "Chưa đạt")
        );

        verify(profileReviewLogRepository, never()).save(any());
    }

    @Test
    void approveProfile_whenNotPendingReview_shouldThrowIllegalStateAndNotSaveLog() {
        User admin = new User();
        admin.setId(99L);
        admin.setEmail("admin@talentlink.org");

        StudentProfile profile = new StudentProfile();
        profile.setId(10L);
        profile.setPrivacyStatus("PUBLIC");

        when(profileService.getCurrentUserByEmail("admin@talentlink.org")).thenReturn(admin);
        when(studentProfileRepository.findById(10L)).thenReturn(Optional.of(profile));

        assertThrows(
                IllegalStateException.class,
                () -> adminReviewService.approveProfile(10L, "admin@talentlink.org")
        );

        verify(studentProfileRepository, never()).save(any());
        verify(profileReviewLogRepository, never()).save(any());
    }
}