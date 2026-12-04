package org.talentlink.talentlink.entity.enums;

public enum RequestStatus {
    PENDING("Đã gửi"),
    FORWARDED("Đã chuyển"),
    ACCEPTED("Đã chấp nhận"),
    REJECTED("Đã từ chối"),
    CANCELLED("Đã hủy"),
    COMPLETED("Hoàn thành");

    private final String displayName;

    RequestStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isInProgress() {
        return this == PENDING || this == FORWARDED;
    }
}