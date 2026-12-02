package org.talentlink.talentlink.service;

import org.springframework.stereotype.Service;

@Service
public class StudentProfileStatusService {

    public static final int MIN_COMPLETION_PERCENTAGE = 60;
    public static final int MIN_SKILL_COUNT = 3;

    public enum ProfileStatus {
        PRIVATE,
        PENDING_REVIEW,
        PUBLIC,
        REJECTED
    }

    public ProfileStatus submitForReview(ProfileStatus currentStatus, int completionPercentage, int skillCount) {
        if (currentStatus != ProfileStatus.PRIVATE && currentStatus != ProfileStatus.REJECTED) {
            throw new IllegalStateException(
                    "Không thể gửi duyệt hồ sơ từ trạng thái hiện tại: " + currentStatus
            );
        }
        if (completionPercentage < MIN_COMPLETION_PERCENTAGE) {
            throw new IllegalStateException(
                    "Hồ sơ cần đạt ít nhất " + MIN_COMPLETION_PERCENTAGE + "% hoàn thiện để gửi duyệt (hiện tại: " + completionPercentage + "%)."
            );
        }
        if (skillCount < MIN_SKILL_COUNT) {
            throw new IllegalStateException(
                    "Hồ sơ cần có ít nhất " + MIN_SKILL_COUNT + " kỹ năng để gửi duyệt (hiện tại: " + skillCount + ")."
            );
        }
        return ProfileStatus.PENDING_REVIEW;
    }

    public ProfileStatus withdrawToPrivate(ProfileStatus currentStatus) {
        if (currentStatus == null) {
            throw new IllegalStateException("Trạng thái hồ sơ không hợp lệ.");
        }
        return ProfileStatus.PRIVATE;
    }

    public ProfileStatus approveToPublic(ProfileStatus currentStatus) {
        if (currentStatus != ProfileStatus.PENDING_REVIEW) {
            throw new IllegalStateException(
                    "Chỉ có thể duyệt công khai hồ sơ đang ở trạng thái Chờ duyệt (hiện tại: " + currentStatus + ")."
            );
        }
        return ProfileStatus.PUBLIC;
    }

    public ProfileStatus rejectFromReview(ProfileStatus currentStatus) {
        if (currentStatus != ProfileStatus.PENDING_REVIEW) {
            throw new IllegalStateException(
                    "Chỉ có thể từ chối hồ sơ đang ở trạng thái Chờ duyệt (hiện tại: " + currentStatus + ")."
            );
        }
        return ProfileStatus.REJECTED;
    }
}