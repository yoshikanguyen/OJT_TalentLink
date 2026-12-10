package org.talentlink.talentlink.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.data.domain.Page;

import java.util.List;

@Schema(description = "Phản hồi danh sách ứng viên công khai có phân trang")
public record CandidatePageResponse(
        @Schema(description = "Danh sách ứng viên trên trang hiện tại")
        List<CandidateSummaryDto> content,

        @Schema(description = "Chỉ số trang hiện tại (bắt đầu từ 0)", example = "0")
        int page,

        @Schema(description = "Số bản ghi tối đa mỗi trang", example = "10")
        int size,

        @Schema(description = "Tổng số ứng viên thỏa điều kiện lọc", example = "25")
        long totalElements,

        @Schema(description = "Tổng số trang", example = "3")
        int totalPages,

        @Schema(description = "Có phải trang đầu tiên không", example = "true")
        boolean first,

        @Schema(description = "Có phải trang cuối cùng không", example = "false")
        boolean last
) {
    public static CandidatePageResponse from(Page<CandidateSummaryDto> pageData) {
        return new CandidatePageResponse(
                pageData.getContent(),
                pageData.getNumber(),
                pageData.getSize(),
                pageData.getTotalElements(),
                pageData.getTotalPages(),
                pageData.isFirst(),
                pageData.isLast()
        );
    }
}
