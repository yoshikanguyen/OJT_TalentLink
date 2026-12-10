package org.talentlink.talentlink.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.talentlink.talentlink.entity.StudentProfile;
import org.talentlink.talentlink.entity.User;

import java.time.LocalDateTime;

@Schema(description = "Thông tin tóm tắt hồ sơ ứng viên công khai")
public record CandidateSummaryDto(
        @Schema(description = "ID hồ sơ sinh viên (student_profiles.id)", example = "10")
        Long studentProfileId,

        @Schema(description = "ID tài khoản người dùng", example = "15")
        Long userId,

        @Schema(description = "Họ và tên ứng viên", example = "Ethan Carter")
        String fullName,

        @Schema(description = "Vị trí mong muốn", example = "Backend Java Developer")
        String desiredPosition,

        @Schema(description = "Địa điểm làm việc mong muốn", example = "TP. Hồ Chí Minh")
        String desiredLocation,

        @Schema(description = "Giới thiệu ngắn gọn", example = "Sinh viên năm cuối chuyên ngành CNTT, có kinh nghiệm Spring Boot")
        String bio,

        @Schema(description = "Đường dẫn ảnh đại diện", example = "/uploads/avatars/sample.png")
        String avatarUrl,

        @Schema(description = "Trạng thái hồ sơ", example = "PUBLIC")
        String privacyStatus,

        @Schema(description = "Mức độ hoàn thiện hồ sơ (0 - 100)", example = "85")
        int completionScore,

        @Schema(description = "Thời điểm tạo hồ sơ")
        LocalDateTime createdAt
) {
    public static CandidateSummaryDto from(StudentProfile profile, int completionScore) {
        User user = profile.getUser();
        return new CandidateSummaryDto(
                profile.getId(),
                user != null ? user.getId() : null,
                user != null ? user.getFullName() : null,
                user != null ? user.getDesiredPosition() : null,
                user != null ? user.getDesiredLocation() : null,
                user != null ? user.getBio() : null,
                user != null ? user.getAvatarUrl() : null,
                profile.getPrivacyStatus(),
                completionScore,
                profile.getCreatedAt()
        );
    }
}