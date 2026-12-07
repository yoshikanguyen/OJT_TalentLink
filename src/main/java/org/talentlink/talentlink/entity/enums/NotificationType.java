package org.talentlink.talentlink.entity.enums;

public enum NotificationType {
    PROFILE_APPROVED("Hồ sơ được duyệt"),
    PROFILE_REJECTED("Hồ sơ bị từ chối"),
    NEW_INTERVIEW_REQUEST("Yêu cầu phỏng vấn mới"),
    INTERVIEW_REQUEST_RESPONDED("Yêu cầu phỏng vấn được trả lời");

    private final String displayName;

    NotificationType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
