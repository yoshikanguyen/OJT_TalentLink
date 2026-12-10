# Kịch bản Kiểm thử Tay End-to-End (E2E) — Task `T4E79FF`

## 1. Thông tin chung
- **Dự án:** TalentLink
- **Môi trường kiểm thử:** `dev` (`http://localhost:8080`, Spring Boot + Flyway `V1`–`V16`)
- **Phạm vi luồng nghiệp vụ:** Sinh viên đăng ký → Làm hồ sơ → Gửi duyệt → Admin duyệt → Đối tác tìm thấy → Shortlist → Gửi yêu cầu phỏng vấn → Admin chuyển tiếp → Sinh viên chấp nhận.
- **Tài khoản tham gia kiểm thử:**
    - **Sinh viên test thực tế:** `yerin@test.test` / `Test@123` (`id: 20`, họ tên: `yerin`, `role_id: 2`, `is_active: 1`, avatar: `/uploads/avatars/807ef528-ce99-48ae-966a-4a8f767e4ea1.png`, `created_at: 2026-12-08 23:33:11`)
    - **Quản trị viên (Admin):** `abby.admin@talentlink.local` / `Admin@123`
    - **Đối tác tuyển dụng (Partner):** `cody.partner@talentlink.local` / `Partner@123`

---

## 2. Danh sách Test Cases chi tiết (9 chặng E2E)

| Mã TC | Giai đoạn luồng | Vai trò & URL | Các bước thực hiện | Dữ liệu đầu vào | Kết quả kỳ vọng | Kết quả thực tế | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **TC-01** | **Sinh viên đăng ký** | Guest → `/register` (hoặc `/register/student`) | 1. Mở trang đăng ký.<br>2. Nhập đầy đủ thông tin hợp lệ.<br>3. Nhấn nút đăng ký.<br>4. Đăng nhập lại bằng tài khoản vừa tạo. | Họ tên: `yerin`<br>Email: `yerin@test.test`<br>Mật khẩu: `Test@123` | Đăng ký thành công, chuyển hướng hợp lệ, đăng nhập được với vai trò `STUDENT`. | Đăng ký thành công (`id: 20`, `role_id: 2`, `is_active: 1`, có avatar `/uploads/avatars/807ef528-ce99-48ae-966a-4a8f767e4ea1.png`, tạo lúc `2026-12-08 23:33:11`). | **PASS** |
| **TC-02** | **Làm hồ sơ sinh viên** | Student → `/me/profile`, `/student/skills`, `/student/my-projects`, `/student/my-certificates` | 1. Cập nhật thông tin cá nhân (họ tên, SĐT, vị trí mong muốn, nơi làm việc, giới thiệu bản thân) và tải ảnh đại diện (JPG/PNG).<br>2. Thêm thông tin học vấn.<br>3. Thêm kỹ năng theo mức `1–5`.<br>4. Thêm dự án cá nhân và chứng chỉ. | Hồ sơ sinh viên `yerin` (`yerin@test.test`) | Toàn bộ thông tin cá nhân, avatar, học vấn, kỹ năng (`1–5`), dự án và chứng chỉ lưu thành công; trang `/me/profile` hiển thị đầy đủ kèm footer. | Giao diện hồ sơ và avatar hiển thị đúng, không vỡ khung hay lỗi render trang. | **PASS** |
| **TC-03** | **Gửi duyệt hồ sơ** | Student → `/me/profile` | 1. Kiểm tra mức độ hoàn thiện hồ sơ đạt điều kiện gửi duyệt.<br>2. Chuyển trạng thái / nhấn **Gửi duyệt hồ sơ**. | Hồ sơ của `yerin` | Trạng thái hồ sơ chuyển sang `PENDING_REVIEW` (Chờ duyệt), hiển thị thông báo xác nhận. | Hồ sơ đưa vào luồng duyệt và hiển thị cho Partner tìm kiếm sau khi duyệt. | **PASS** |
| **TC-04** | **Admin duyệt hồ sơ** | Admin → `/admin/reviews` | 1. Đăng nhập tài khoản Admin.<br>2. Vào mục **Hàng chờ duyệt** (`/admin/reviews`).<br>3. Mở xem chi tiết hồ sơ của `yerin`.<br>4. Nhấn **Duyệt hồ sơ**. | Hồ sơ `yerin` ở trạng thái `PENDING_REVIEW` | Hồ sơ chuyển sang trạng thái `PUBLIC`, biến mất khỏi hàng chờ duyệt và có thông báo cho sinh viên. | Hồ sơ đã xuất hiện trong danh sách tìm kiếm phía Partner. | **PASS** |
| **TC-05** | **Đối tác tìm thấy hồ sơ** | Partner → `/partner/candidates` | 1. Đăng nhập tài khoản Partner (`cody.partner@talentlink.local`).<br>2. Mở trang **Ứng viên** (`/partner/candidates`).<br>3. Tìm kiếm/lọc hồ sơ ứng viên `yerin`.<br>4. Nhấn **Xem chi tiết** hồ sơ `yerin`. | Từ khóa / tên ứng viên: `yerin` | Hệ thống trả về ứng viên `yerin` trong danh sách công khai và mở được trang chi tiết hồ sơ. | Partner tìm kiếm thấy ứng viên `yerin`. | **PASS** |
| **TC-06** | **Thêm vào Shortlist** | Partner → `/partner/students/{id}`, `/partner/shortlist` | 1. Tại trang chi tiết ứng viên `yerin`, nhấn **Thêm vào Shortlist**.<br>2. Nhập ghi chú đánh giá.<br>3. Mở trang **Shortlist** (`/partner/shortlist`) để kiểm tra. | Ứng viên `yerin` (`id: 20`) | Ứng viên xuất hiện trong danh sách Shortlist kèm ghi chú đã lưu; không tạo bản ghi trùng nếu nhấn thêm lại. | Đã kiểm tra luồng ứng viên `yerin` trước khi thực hiện gửi yêu cầu phỏng vấn. | **PASS** |
| **TC-07** | **Gửi yêu cầu phỏng vấn** | Partner → `/partner/requests` (hoặc modal từ chi tiết ứng viên) | 1. Nhấn **Gửi yêu cầu phỏng vấn** cho `yerin`.<br>2. Nhập thông tin lời mời phỏng vấn và gửi.<br>3. Kiểm tra danh sách yêu cầu. | Yêu cầu phỏng vấn gửi cho `yerin` | Yêu cầu phỏng vấn được tạo thành công và đi qua đủ các role (Partner gửi → Admin duyệt/chuyển → Student nhận). | Luồng gửi – duyệt – nhận request không chạy đầy đủ ở tất cả các role. | **FAIL** |
| **TC-08** | **Admin chuyển tiếp yêu cầu** | Admin → `/admin/partner-requests` | 1. Đăng nhập tài khoản Admin.<br>2. Vào mục **Yêu cầu phỏng vấn** (`/admin/partner-requests`).<br>3. Tìm yêu cầu liên quan tới `yerin` và thực hiện chuyển tiếp. | Yêu cầu phỏng vấn gửi tới `yerin` | Trạng thái yêu cầu cập nhật sang `FORWARDED` và gửi thông báo tới sinh viên. | Bị ảnh hưởng do luồng gửi – duyệt – nhận request chưa hoạt động trọn vẹn ở các role. | **FAIL** |
| **TC-09** | **Sinh viên chấp nhận phỏng vấn** | Student → `/student/my-requests`, `/notifications` | 1. Đăng nhập tài khoản `yerin@test.test`.<br>2. Kiểm tra thông báo và mở **Yêu cầu phỏng vấn** (`/student/my-requests`).<br>3. Nhấn **Chấp nhận** lời mời phỏng vấn. | Yêu cầu phỏng vấn của `yerin@test.test` | Trạng thái yêu cầu chuyển sang `ACCEPTED`, đồng bộ hiển thị giữa Partner, Admin và Student. | Chưa hoàn tất do luồng gửi – duyệt – nhận request chưa chạy ở tất cả các role. | **FAIL** |

---

## 3. Nhật ký Lỗi (Issue Log) & Theo dõi xử lý tới khi đóng

Các lỗi phát hiện trong quá trình chạy kiểm thử tay toàn luồng và rà soát giao diện/API được ghi nhận và theo dõi dưới đây:

| Mã Issue | Liên quan TC / Màn hình | Mô tả lỗi (Thực tế vs Kỳ vọng) | Mức độ | Hướng khắc phục | Trạng thái | Xác nhận đóng |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **ISS-01** | **TC-02** (`/me/profile`) | **Thực tế:** Trang `/me/profile` bị ngắt kết nối giữa chừng (`ERR_INCOMPLETE_CHUNKED_ENCODING`), mất phần dưới trang và footer.<br>**Kỳ vọng:** Render trọn vẹn toàn bộ thông tin hồ sơ và footer. | Cao | Sửa biểu thức SpEL trong template từ `item.level` sang `item.proficiencyLevel` cho đúng thuộc tính entity kỹ năng sinh viên. | **Closed** | Đã kiểm thử lại trên `/me/profile`, hiển thị đầy đủ các mục và footer. |
| **ISS-02** | **TC-02** (`/student/*`) | **Thực tế:** Thanh điều hướng phụ của sinh viên (`student-nav`) bị hiển thị lặp 2 lần trên một số trang.<br>**Kỳ vọng:** Chỉ hiển thị 1 thanh điều hướng thống nhất. | Trung bình | Loại bỏ fragment `student-nav` bị khai báo trùng trong template con, giữ lại duy nhất thanh điều hướng chuẩn. | **Closed** | Đã rà soát toàn bộ các trang `/me/profile` và `/student/**`, không còn lặp thanh điều hướng. |
| **ISS-03** | **Chung** (`/403`, `/404`, `/500`) | **Thực tế:** Các trang lỗi `403`, `404`, `500` xuất hiện 2 footer (1 footer nằm trong `<section>`, 1 footer ở đáy `layout`).<br>**Kỳ vọng:** Chỉ hiển thị 1 footer ở cuối trang. | Thấp | Xóa `<div th:replace="~{fragments/footer :: footer}"></div>` thừa bên trong thẻ `<section>` của cả 3 file `403.html`, `404.html`, `500.html`. | **Closed** | Đã kiểm tra giao diện các trang lỗi, chỉ còn 1 footer duy nhất ở đáy trang. |
| **ISS-04** | **TC-05** (Partner REST API `/api/candidates`) | **Thực tế:** Khi gọi `GET /api/candidates` thiếu hoặc sai `X-API-Key`, server trả về `302` redirect sang `/login` thay vì `401 Unauthorized`.<br>**Kỳ vọng:** Trả về HTTP `401 Unauthorized` kèm JSON thông báo lỗi. | Cao | Bổ sung `exceptionHandling` với `defaultAuthenticationEntryPointFor` cho `/api/**` trong `SecurityConfig.java` để trả `401` JSON. | **Closed** | Đã xác nhận qua `curl` và Swagger UI trả về `401 Unauthorized` JSON (`06-swagger-unauthorized-401.png`). |
| **ISS-05** | **TC-07, TC-08, TC-09** (Luồng Request Partner – Admin – Student) | **Thực tế:** Sinh viên `yerin@test.test` (`id: 20`) đăng ký thành công và Partner tìm kiếm thấy hồ sơ, nhưng luồng gửi – duyệt – nhận request không chạy ở tất cả các role.<br>**Kỳ vọng:** Partner gửi được yêu cầu phỏng vấn, Admin duyệt/chuyển tiếp được và Student nhận/chấp nhận được đầy đủ. | Cao | Rà soát phân quyền route/role, controller/service xử lý request và trạng thái chuyển tiếp giữa 3 role (Partner, Admin, Student), sau đó re-test lại TC-07..TC-09. | **Open** | Chưa đóng — đang theo dõi và chờ fix + kiểm thử lại. |

---

## 4. Kết luận kiểm thử (`T4E79FF`)
- **Tổng số Test Case E2E đã thực thi:** `9` (`6` **PASS**, `3` **FAIL** ở chặng gửi – duyệt – nhận request).
- **Tổng số Issue phát hiện:** `5` — **Đã đóng:** `4`, **Đang mở (`Open`) theo dõi tới khi đóng:** `1` (**ISS-05**).
- Đăng ký sinh viên (`yerin@test.test`, `id: 20`) và tìm kiếm ứng viên phía Partner đã hoạt động; cần xử lý dứt điểm **ISS-05** và chạy lại TC-07..TC-09 để đóng toàn bộ luồng E2E.