package org.talentlink.talentlink.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.talentlink.talentlink.entity.enums.RequestMode;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreatePartnerRequestForm {

    @NotBlank(message = "Vui lòng nhập vị trí tuyển dụng.")
    @Size(max = 150, message = "Vị trí tuyển dụng tối đa 150 ký tự.")
    private String position;

    @NotNull(message = "Vui lòng chọn hình thức phỏng vấn.")
    private RequestMode mode;

    @NotNull(message = "Vui lòng chọn thời gian đề xuất.")
    @Future(message = "Thời gian đề xuất phải sau thời điểm hiện tại.")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime proposedAt;

    @Size(max = 1000, message = "Ghi chú tối đa 1000 ký tự.")
    private String note;
}