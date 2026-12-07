package org.talentlink.talentlink.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.talentlink.talentlink.entity.Notification;
import org.talentlink.talentlink.entity.PartnerRequest;
import org.talentlink.talentlink.entity.User;
import org.talentlink.talentlink.entity.enums.NotificationType;
import org.talentlink.talentlink.repository.NotificationRepository;
import org.talentlink.talentlink.repository.UserRepository;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public Page<Notification> getUserNotifications(Long userId, Boolean unreadOnly, Pageable pageable) {
        if (Boolean.TRUE.equals(unreadOnly)) {
            return notificationRepository.findByRecipientUser_IdAndIsReadOrderByCreatedAtDesc(userId, false, pageable);
        }
        return notificationRepository.findByRecipientUser_IdOrderByCreatedAtDesc(userId, pageable);
    }

    @Transactional(readOnly = true)
    public long countUnread(Long userId) {
        if (userId == null) {
            return 0L;
        }
        return notificationRepository.countByRecipientUser_IdAndIsReadFalse(userId);
    }

    public Notification markAsReadAndGetTarget(Long notificationId, Long userId) {
        Notification notification = notificationRepository.findByIdAndRecipientUser_Id(notificationId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy thông báo."));

        if (!Boolean.TRUE.equals(notification.getIsRead())) {
            notification.setIsRead(true);
            notification.setReadAt(LocalDateTime.now());
            notificationRepository.save(notification);
        }
        return notification;
    }

    public int markAllAsRead(Long userId) {
        return notificationRepository.markAllAsReadByUserId(userId, LocalDateTime.now());
    }

    public void notifyProfileApproved(Long studentUserId, String note) {
        createNotification(
                studentUserId,
                NotificationType.PROFILE_APPROVED,
                "Hồ sơ đã được duyệt",
                (note != null && !note.isBlank()) ? note.trim() : "Hồ sơ sinh viên của bạn đã được phê duyệt.",
                "/me/profile"
        );
    }

    public void notifyProfileRejected(Long studentUserId, String reason) {
        createNotification(
                studentUserId,
                NotificationType.PROFILE_REJECTED,
                "Hồ sơ bị từ chối",
                (reason != null && !reason.isBlank()) ? "Lý do: " + reason.trim() : "Hồ sơ sinh viên của bạn chưa đạt yêu cầu duyệt.",
                "/me/profile"
        );
    }

    public void notifyNewInterviewRequest(PartnerRequest request) {
        if (request == null || request.getStudentProfile() == null || request.getStudentProfile().getUser() == null) {
            return;
        }
        Long studentUserId = request.getStudentProfile().getUser().getId();
        String position = request.getPosition() != null ? request.getPosition() : "vị trí phỏng vấn";
        createNotification(
                studentUserId,
                NotificationType.NEW_INTERVIEW_REQUEST,
                "Yêu cầu phỏng vấn mới",
                "Bạn có lời mời phỏng vấn cho vị trí: " + position + ".",
                "/student/my-requests"
        );
    }

    public void notifyInterviewRequestResponded(PartnerRequest request, String actionSummary) {
        if (request == null || request.getPartnerUser() == null) {
            return;
        }
        Long partnerUserId = request.getPartnerUser().getId();
        String position = request.getPosition() != null ? request.getPosition() : "yêu cầu phỏng vấn";
        createNotification(
                partnerUserId,
                NotificationType.INTERVIEW_REQUEST_RESPONDED,
                "Yêu cầu phỏng vấn được phản hồi",
                "Yêu cầu cho vị trí '" + position + "' đã " + actionSummary + ".",
                "/partner/requests"
        );
    }

    private void createNotification(Long recipientUserId,
                                    NotificationType type,
                                    String title,
                                    String message,
                                    String targetUrl) {
        User recipient = userRepository.findById(recipientUserId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy người nhận thông báo."));

        Notification notification = Notification.builder()
                .recipientUser(recipient)
                .type(type)
                .title(title)
                .message(message)
                .targetUrl(targetUrl)
                .isRead(false)
                .build();

        notificationRepository.save(notification);
    }
}