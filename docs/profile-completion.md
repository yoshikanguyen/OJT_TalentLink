# Quy tắc tính % hoàn thiện hồ sơ sinh viên (Task T4E79F0)

Tổng điểm hoàn thiện của hồ sơ sinh viên được tính trên thang **100%**, dựa trên các phần thông tin cốt lõi trên trang hồ sơ (`/me/profile`) cùng danh sách dự án và chứng chỉ của sinh viên.

## Bảng trọng số và điều kiện hoàn thiện

| Phần hồ sơ | Trọng số | Điều kiện tính hoàn thiện | Đích điều hướng khi bấm vào |
| :--- | :---: | :--- | :--- |
| Thông tin cơ bản | **25%** | Gồm 4 trường (`fullName`, `bio`, `desiredPosition`, `desiredLocation`); mỗi trường hợp lệ chiếm `6.25%` (`25% / 4`), đạt trọn `25%` khi điền đủ cả 4 trường | `/me/profile#section-basic-info` |
| Học vấn | **20%** | Có ít nhất 1 bản ghi học vấn (`educations` không rỗng) | `/me/profile#section-educations` |
| Kỹ năng | **20%** | Có ít nhất 1 kỹ năng đã gắn (`groupedSkills` có ít nhất 1 phần tử không rỗng) | `/me/profile#section-skills` |
| Dự án cá nhân | **20%** | Có ít nhất 1 dự án (`projects` không rỗng) | `/student/my-projects` |
| Chứng chỉ | **15%** | Có ít nhất 1 chứng chỉ (`certificates` không rỗng) | `/student/my-certificates` |

## Cách tính tổng % và phần còn thiếu

- **Tổng điểm thô:** Cộng dồn điểm từng phần (`basicScore + educationScore + skillsScore + projectsScore + certificatesScore`).
- **Làm tròn và giới hạn:** Làm tròn bằng `Math.round(score)` và kẹp trong khoảng `[0, 100]`.
- **Danh sách phần còn thiếu:**
    - Nếu `Thông tin cơ bản` chưa đủ 4/4 trường: đưa vào danh sách thiếu kèm số `%` còn lại tương ứng (`round(25 - basicScore)`, tối thiểu `1%`) và trỏ tới `/me/profile#section-basic-info`.
    - Các phần `Học vấn`, `Kỹ năng`, `Dự án cá nhân`, `Chứng chỉ` khi chưa đạt điều kiện sẽ xuất hiện trong danh sách thiếu với đúng trọng số tương ứng (`20%`, `20%`, `20%`, `15%`) và đường dẫn tới khu vực/trang cập nhật tương ứng.