# Security Checklist — TalentLink

Danh sách kiểm tra bảo mật ứng dụng web trước khi bàn giao/merge. Mỗi mục dưới đây phải có bằng chứng kiểm thử tự động bằng `MockMvc`.

## 1. Truy cập chéo bằng đổi ID trên URL (IDOR / Broken Object Level Authorization)
- [ ] Mọi endpoint thao tác/xem tài nguyên theo `{id}` (dự án của sinh viên, yêu cầu phỏng vấn, hồ sơ cá nhân, thông báo...) đều kiểm tra quyền sở hữu (`ownerId` / `studentProfile.user.id` / `partnerUser.id`) hoặc vai trò (`ADMIN` / `PARTNER` / `STUDENT`).
- [ ] Không tin tưởng `id` truyền lên từ URL hay form khi chưa đối chiếu với user đang đăng nhập.
- [ ] Khi truy cập chéo sang tài nguyên của người khác, hệ thống từ chối hợp lệ (redirect kèm thông báo lỗi hoặc trả `403`/`404`, không lộ dữ liệu và không sửa/xóa nhầm).
- [ ] **MockMvc test:** Đăng nhập bằng user A nhưng gọi endpoint sửa/xóa/xem tài nguyên thuộc về user B -> xác nhận bị chặn và service/repository không thực thi thao tác trái phép.

## 2. Form thiếu CSRF (Cross-Site Request Forgery)
- [ ] Spring Security giữ bật CSRF protection cho các request làm thay đổi trạng thái (`POST`, `PUT`, `PATCH`, `DELETE`); không tắt CSRF toàn cục hay mở rộng `.ignoringRequestMatchers(...)` bừa bãi.
- [ ] Mọi form HTML gửi bằng `POST` đều kèm CSRF token (Thymeleaf tự chèn khi dùng `th:action` với Spring Security).
- [ ] **MockMvc test:** Gửi `POST` tới endpoint thay đổi dữ liệu khi **không** có `.with(csrf())` -> xác nhận trả về `403 Forbidden` (`status().isForbidden()`).

## 3. Tải file độc hại (Malicious / Unsafe File Upload)
- [ ] Kiểm tra MIME type / `Content-Type` thực tế và phần mở rộng file (extension allowlist), chặn file thực thi/script (`.exe`, `.sh`, `.bat`, `.js`, `.html`, `.svg` nếu không xử lý an toàn...).
- [ ] Giới hạn kích thước file (`max-file-size`, `max-request-size`) và chuẩn hóa tên file (tránh path traversal như `../`, không ghi đè trực tiếp tên gốc thiếu kiểm soát).
- [ ] **MockMvc test:** Gửi `multipart(...)` với file không được phép (sai định dạng/đuôi hoặc vượt dung lượng) -> xác nhận bị từ chối và không lưu file.

## 4. Lộ thông tin liên hệ (Contact Information Exposure)
- [ ] Thông tin liên hệ nhạy cảm (email cá nhân, số điện thoại, thông tin liên hệ riêng tư của sinh viên/người dùng) chỉ hiển thị cho chủ tài khoản, role được phép, hoặc khi luồng nghiệp vụ cho phép.
- [ ] Không trả thừa field nhạy cảm ra model/view khi hồ sơ ở trạng thái riêng tư (`PRIVATE`) hoặc chưa đủ điều kiện truy cập.
- [ ] **MockMvc test:** Gọi view/endpoint hiển thị hồ sơ/danh sách ở ngữ cảnh không được phép xem liên hệ -> xác nhận response/model không chứa email/số điện thoại nhạy cảm hoặc bị chặn truy cập.

## 5. XSS khi hiển thị nội dung người dùng nhập (`th:text` thay vì `th:utext`)
- [ ] Trong toàn bộ template Thymeleaf (`.html`), ưu tiên dùng `th:text` (tự động escape HTML) cho dữ liệu do người dùng nhập (`fullName`, `bio`, `note`, tên kỹ năng, tên dự án, lý do từ chối/hủy...).
- [ ] Chỉ dùng `th:utext` khi thật sự cần render HTML đã được sanitize an toàn; rà soát tuyệt đối không để payload `<script>...</script>` hay `onerror=...` thực thi.
- [ ] **MockMvc test:** Gửi/render chuỗi chứa payload XSS như `<script>alert('xss')</script>` -> xác nhận HTML trả về đã escape (`&lt;script&gt;`) chứ không xuất hiện raw `<script>alert('xss')</script>`.