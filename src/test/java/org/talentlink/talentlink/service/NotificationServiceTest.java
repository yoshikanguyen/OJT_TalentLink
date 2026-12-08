package org.talentlink.talentlink.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.talentlink.talentlink.repository.UserRepository;
import org.talentlink.talentlink.entity.Notification;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.entity.enums.NotificationType;
import org.talentlink.talentlink.repository.NotificationRepository;
import org.talentlink.talentlink.repository.UserRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private NotificationService notificationService;

    private User studentUser;
    private User partnerUser;

    @BeforeEach
    void setUp() {
        studentUser = new User();
        studentUser.setId(20L);

        partnerUser = new User();
        partnerUser.setId(10L);
    }

    @Test
    void notifyProfileApproved_shouldCreateNotificationWithProfileUrl() {
        when(userRepository.findById(20L)).thenReturn(Optional.of(studentUser));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        notificationService.notifyProfileApproved(20L, "Hồ sơ đạt chuẩn");

        verify(notificationRepository).save(argThat(n ->
                n.getType() == NotificationType.PROFILE_APPROVED &&
                        "/me/profile".equals(n.getTargetUrl()) &&
                        Boolean.FALSE.equals(n.getIsRead())
        ));
    }

    @Test
    void notifyNewInterviewRequest_shouldCreateNotificationForStudent() {
        StudentProfile profile = new StudentProfile();
        profile.setId(100L);
        profile.setUser(studentUser);

        PartnerRequest request = new PartnerRequest();
        request.setPosition("Backend Developer");
        request.setStudentProfile(profile);

        when(userRepository.findById(20L)).thenReturn(Optional.of(studentUser));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        notificationService.notifyNewInterviewRequest(request);

        verify(notificationRepository).save(argThat(n ->
                n.getType() == NotificationType.NEW_INTERVIEW_REQUEST &&
                        "/student/my-requests".equals(n.getTargetUrl())
        ));
    }

    @Test
    void markAsReadAndGetTarget_whenUnread_shouldMarkReadAndReturnTargetUrl() {
        Notification notification = Notification.builder()
                .id(1L)
                .recipientUser(studentUser)
                .targetUrl("/student/my-requests")
                .isRead(false)
                .build();

        when(notificationRepository.findByIdAndRecipientUser_Id(1L, 20L))
                .thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        Notification result = notificationService.markAsReadAndGetTarget(1L, 20L);

        assertTrue(result.getIsRead());
        assertNotNull(result.getReadAt());
        assertEquals("/student/my-requests", result.getTargetUrl());
    }

    @Test
    void markAsReadAndGetTarget_whenOwnerAndUnread_shouldMarkReadAndSave() {
        Notification notification = new Notification();
        notification.setId(5L);
        notification.setIsRead(false);
        notification.setTargetUrl("/student/my-requests");

        when(notificationRepository.findByIdAndRecipientUser_Id(5L, 20L))
                .thenReturn(Optional.of(notification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        Notification result = notificationService.markAsReadAndGetTarget(5L, 20L);

        assertTrue(Boolean.TRUE.equals(result.getIsRead()));
        assertNotNull(result.getReadAt());
        assertEquals("/student/my-requests", result.getTargetUrl());
        verify(notificationRepository).save(notification);
    }

    @Test
    void markAsReadAndGetTarget_whenNotOwnerOrMissing_shouldThrowIllegalArgument() {
        when(notificationRepository.findByIdAndRecipientUser_Id(5L, 999L))
                .thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> notificationService.markAsReadAndGetTarget(5L, 999L));

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void markAllAsRead_shouldDelegateToRepository() {
        when(notificationRepository.markAllAsReadByUserId(eq(20L), any())).thenReturn(3);

        int updated = notificationService.markAllAsRead(20L);

        assertEquals(3, updated);
        verify(notificationRepository).markAllAsReadByUserId(eq(20L), any());
    }

    @Test
    void notifyNewInterviewRequest_shouldCreateNotificationForStudentUser() {
        User studentUser = new User();
        studentUser.setId(30L);

        StudentProfile profile = new StudentProfile();
        profile.setId(12L);
        profile.setUser(studentUser);

        PartnerRequest request = new PartnerRequest();
        request.setId(77L);
        request.setPosition("Fullstack Engineer");
        request.setStudentProfile(profile);

        when(userRepository.findById(30L)).thenReturn(Optional.of(studentUser));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(inv -> inv.getArgument(0));

        notificationService.notifyNewInterviewRequest(request);

        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void notifyProfileApproved_whenRecipientMissing_shouldThrowIllegalArgument() {
        when(userRepository.findById(888L)).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> notificationService.notifyProfileApproved(888L, "OK"));
    }
}