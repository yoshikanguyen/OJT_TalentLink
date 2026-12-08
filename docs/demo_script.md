# TalentLink — Tài liệu hướng dẫn & Kịch bản Demo bảo vệ (Task `T4E79FE`)

## 1. Giới thiệu tổng quan
**TalentLink** là nền tảng kết nối **Sinh viên**, **Đối tác tuyển dụng (Partner)** và **Quản trị viên (Admin)**. Hệ thống hỗ trợ sinh viên xây dựng hồ sơ năng lực (thông tin cá nhân, học vấn, kỹ năng, dự án, chứng chỉ), đối tác tìm kiếm/lọc ứng viên công khai, quản lý shortlist và gửi yêu cầu phỏng vấn, còn quản trị viên điều phối duyệt hồ sơ, quản lý tài khoản, danh mục kỹ năng, yêu cầu phỏng vấn và theo dõi thống kê hệ thống.

---

## 2. Yêu cầu cài đặt
Trước khi chạy dự án ở môi trường local, hãy chuẩn bị:
* **JDK:** Java 17 trở lên (khuyến nghị Java 21 tương thích cấu hình Spring Boot hiện tại).
* **Build tool:** Gradle Wrapper (`./gradlew` trên Linux/macOS hoặc `.\gradlew.bat` trên Windows).
* **Cơ sở dữ liệu:** PostgreSQL hoặc MySQL (tùy cấu hình `spring.datasource.*` trong `src/main/resources/application.yml` hoặc `application.properties`).
* **Trình duyệt:** Chrome / Edge / Firefox bản mới để kiểm tra giao diện trên cả màn hình rộng (`1366px`) và màn hình di động (`375px`).

---

## 3. Cách chạy ứng dụng & kiểm thử

### 3.1. Cấu hình môi trường & cơ sở dữ liệu
1. Khởi động dịch vụ cơ sở dữ liệu và tạo database cho TalentLink (nếu chưa có).
2. Kiểm tra thông tin kết nối DB, cổng chạy (`server.port`, mặc định `8080`) và thư mục lưu tệp tải lên (avatar, chứng chỉ, logo công ty) trong file cấu hình của ứng dụng.
3. Nạp dữ liệu mẫu/demo (xem mục **6. Dữ liệu demo đồng bộ**).

### 3.2. Khởi chạy ứng dụng Spring Boot
Trên Windows (PowerShell / CMD):
```powershell
.\gradlew.bat bootRun
```

Trên Linux / macOS:
```bash
./gradlew bootRun
```

Sau khi ứng dụng khởi động thành công, truy cập tại:
* Trang chủ: `http://localhost:8080/`
* Trang đăng nhập: `http://localhost:8080/login`

### 3.3. Chạy bộ kiểm thử tự động
Trên Windows:
```powershell
.\gradlew.bat test
```

Trên Linux / macOS:
```bash
./gradlew test
```

---

## 4. Tài khoản mẫu từng vai trò
> **Lưu ý đối chiếu `role_id`:** Hãy kiểm tra bảng `roles` hoặc `RoleMappingHelper` trong dự án trước khi nạp SQL để đảm bảo mã vai trò (`ADMIN`, `PARTNER`, `STUDENT`) khớp với bảng phân quyền của bạn. Dưới đây là bộ tài khoản mẫu chuẩn cho 3 vai trò:

| Vai trò | Email đăng nhập | Mật khẩu mẫu | Ghi chú sử dụng trong demo |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin)** | `abby.admin@talentlink.local` | `Admin@123` | Duyệt hồ sơ chờ duyệt, quản lý tài khoản, danh mục kỹ năng, chuyển yêu cầu phỏng vấn, xem dashboard thống kê |
| **Đối tác (Partner)** | `bobby.partner@talentlink.local` | `Partner@123` | Tìm kiếm/lọc ứng viên công khai, xem chi tiết hồ sơ, thao tác shortlist & ghi chú, gửi yêu cầu phỏng vấn |
| **Sinh viên (Student)** | `ethan.student@talentlink.local` | `Student@123` | Cập nhật hồ sơ cá nhân, học vấn, kỹ năng, dự án, chứng chỉ; tiếp nhận và phản hồi yêu cầu phỏng vấn |

---

## 5. Ảnh chụp các màn hình chính (`localhost`)
Nên chụp ảnh giao diện thực tế trên `localhost` sau khi đã nạp dữ liệu demo và đặt vào thư mục `docs/screenshots/`:

1. **Màn hình đăng nhập (`/login`)**
   * File đề xuất: `docs/screenshots/01-login.png`
   * Nội dung minh họa: Form đăng nhập tiếng Việt có dấu, nút ẩn/hiện mật khẩu, liên kết quên mật khẩu và đăng ký sinh viên.
2. **Bảng điều khiển quản trị (`/admin`)**
   * File đề xuất: `docs/screenshots/02-admin-dashboard.png`
   * Nội dung minh họa: Các biểu đồ thống kê hồ sơ theo trạng thái, top 10 kỹ năng, yêu cầu phỏng vấn và đăng ký 30 ngày.
3. **Hàng chờ duyệt hồ sơ & Quản trị tài khoản (`/admin/reviews`, `/admin/users`)**
   * File đề xuất: `docs/screenshots/03-admin-reviews-users.png`
   * Nội dung minh họa: Danh sách hồ sơ chờ duyệt, thao tác duyệt/từ chối kèm lý do, quản lý trạng thái tài khoản.
4. **Tìm kiếm ứng viên & Chi tiết hồ sơ (`/partner/candidates`, `/partner/students/{id}`)**
   * File đề xuất: `docs/screenshots/04-partner-candidates.png`
   * Nội dung minh họa: Bộ lọc từ khóa, địa điểm, kỹ năng & mức tối thiểu, điểm hoàn thiện hồ sơ, avatar kèm fallback chữ cái đầu.
5. **Shortlist & Gửi yêu cầu phỏng vấn (`/partner/shortlist`, `/partner/requests`)**
   * File đề xuất: `docs/screenshots/05-partner-shortlist-requests.png`
   * Nội dung minh họa: Danh sách shortlist, cập nhật ghi chú, modal tạo yêu cầu phỏng vấn và theo dõi trạng thái yêu cầu.
6. **Hồ sơ sinh viên & Phản hồi yêu cầu phỏng vấn (`/me/profile`, `/student/my-requests`)**
   * File đề xuất: `docs/screenshots/06-student-profile-requests.png`
   * Nội dung minh họa: Thông tin cá nhân, học vấn, kỹ năng, dự án, chứng chỉ và màn hình sinh viên chấp nhận/chốt lịch hoặc từ chối lời mời phỏng vấn.
7. **Kiểm tra Responsive trên màn hình `375px` và `1366px`**
   * File đề xuất: `docs/screenshots/07-responsive-375-1366.png`
   * Nội dung minh họa: So sánh bố cục không vỡ khung, không tràn ngang ở `375px` và cân đối ở `1366px`.

---

## 6. Dữ liệu demo đồng bộ
Bộ dữ liệu dưới đây được thiết kế đồng bộ giữa **Admin**, **Partner** và **Student** để chạy trơn tru kịch bản demo 15 phút (hãy đối chiếu tên cột/bảng thực tế trong entity của project trước khi thực thi):

### 6.1. Tài khoản người dùng (`users`)
* **Admin (1 tài khoản):** `abby.admin@talentlink.local` — *Abby Vance* (`0901000001`, active).
* **Đối tác (3 tài khoản):**
  * `bobby.partner@talentlink.local` — *Bobby Mercer* (`0901000002`, active) — Công ty: *MerceTech Solutions*.
  * `cody.partner@talentlink.local` — *Cody Sterling* (`0901000003`, active) — Công ty: *Sterling Digital*.
  * `daisy.partner@talentlink.local` — *Daisy Brooks* (`0901000004`, active) — Công ty: *Brooks Labs*.
* **Sinh viên (5 tài khoản trọng tâm cho demo, mở rộng tới 15 tài khoản):**
  * `ethan.student@talentlink.local` — *Ethan Carter* (Hồ sơ `PUBLIC`, Backend Java / Spring Boot, TP. Hồ Chí Minh).
  * `fiona.student@talentlink.local` — *Fiona Gallagher* (Hồ sơ `PUBLIC`, Frontend React / TypeScript, TP. Hồ Chí Minh).
  * `george.student@talentlink.local` — *George Miller* (Hồ sơ `PENDING_REVIEW`, Fullstack Node.js / SQL, Hà Nội — dùng để Admin duyệt ngay trong buổi demo).
  * `hannah.student@talentlink.local` — *Hannah Abbott* (Hồ sơ `PUBLIC`, Data / Python, Đà Nẵng).
  * `isaac.student@talentlink.local` — *Isaac Bennett* (Hồ sơ `REJECTED` hoặc `PRIVATE`, QA / Automation).

### 6.2. Danh mục kỹ năng & kỹ năng sinh viên
* **Danh mục kỹ năng (`skills`):** `Java` (Backend), `Spring Boot` (Backend), `React` (Frontend), `PostgreSQL` (Database), `Docker` (DevOps).
* **Gán kỹ năng mẫu:**
  * *Ethan Carter:* `Java` (Mức 4/5), `Spring Boot` (Mức 4/5), `PostgreSQL` (Mức 3/5).
  * *Fiona Gallagher:* `React` (Mức 4/5), `PostgreSQL` (Mức 3/5).
  * *George Miller:* `Java` (Mức 3/5), `Docker` (Mức 3/5).

### 6.3. Shortlist & Yêu cầu phỏng vấn (`partner_shortlists`, `interview_requests`)
* **Shortlist của `bobby.partner@talentlink.local`:** Đã có *Fiona Gallagher* với ghi chú `"Phù hợp vị trí Frontend Junior"`.
* **Yêu cầu phỏng vấn mẫu:**
  * Yêu cầu #1: *Bobby Mercer* gửi lời mời vị trí `"Lập trình viên Backend Java"` cho *Ethan Carter* (trạng thái `FORWARDED`, chờ sinh viên phản hồi chốt lịch hoặc từ chối trong buổi demo).
  * Yêu cầu #2: *Cody Sterling* gửi lời mời vị trí `"Frontend Developer"` cho *Fiona Gallagher* (trạng thái `PENDING`, chờ Admin chuyển tiếp).

---

## 7. Kịch bản Demo 15 phút cho buổi bảo vệ

| Thời lượng | Bước | Vai trò & Màn hình | Nội dung trình bày & thao tác trực tiếp | Kỳ vọng kết quả |
| :--- | :--- | :--- | :--- | :--- |
| **00:00 – 02:00** (2 phút) | **1. Tổng quan & Phân quyền** | Trang chủ (`/`) & Đăng nhập (`/login`) | Giới thiệu bài toán kết nối 3 vai trò (`ADMIN`, `PARTNER`, `STUDENT`), giao diện tiếng Việt có dấu, responsive `375px` & `1366px`, và cơ chế phân quyền/bảo vệ route (`403` khi sai vai trò). | Người nghe nắm rõ kiến trúc luồng nghiệp vụ và giao diện tổng thể. |
| **02:00 – 05:30** (3.5 phút) | **2. Luồng Sinh viên** | **Student** (`ethan.student@talentlink.local`) → `/me/profile`, `/student/skills`, `/student/my-projects`, `/student/my-certificates` | Đăng nhập tài khoản sinh viên, kiểm tra thông tin cá nhân, avatar + fallback chữ cái đầu, kỹ năng theo nhóm, dự án và chứng chỉ; cập nhật thử một thông tin và lưu. | Dữ liệu hồ sơ cập nhật thành công, hiển thị thông báo tiếng Việt rõ ràng. |
| **05:30 – 09:30** (4 phút) | **3. Luồng Đối tác: Tìm kiếm, Shortlist & Mời phỏng vấn** | **Partner** (`bobby.partner@talentlink.local`) → `/partner/candidates`, `/partner/shortlist`, `/partner/requests` | Lọc ứng viên theo từ khóa/địa điểm/kỹ năng & mức tối thiểu; vào xem chi tiết *Ethan Carter*; thêm *Ethan* vào shortlist (minh họa xử lý trùng lặp/ghi chú nếu có); mở modal gửi yêu cầu phỏng vấn mới và kiểm tra danh sách yêu cầu đã gửi. | Bộ lọc trả về đúng ứng viên công khai, shortlist lưu ghi chú và yêu cầu phỏng vấn tạo thành công ở trạng thái chờ xử lý. |
| **09:30 – 12:30** (3 phút) | **4. Luồng Quản trị: Duyệt hồ sơ, Chuyển yêu cầu & Thống kê** | **Admin** (`abby.admin@talentlink.local`) → `/admin/reviews`, `/admin/partner-requests`, `/admin/users`, `/admin` | Vào hàng chờ duyệt xem hồ sơ *George Miller* (`PENDING_REVIEW`) và thực hiện **Duyệt** (hoặc minh họa case **Từ chối** có nhập lý do); vào quản lý yêu cầu phỏng vấn thực hiện **Chuyển cho sinh viên**; mở dashboard thống kê xem biểu đồ cập nhật. | Hồ sơ chuyển sang `PUBLIC`, yêu cầu chuyển trạng thái sang `FORWARDED`, biểu đồ dashboard phản ánh dữ liệu. |
| **12:30 – 14:00** (1.5 phút) | **5. Sinh viên phản hồi lịch phỏng vấn & Thông báo** | **Student** (`ethan.student@talentlink.local`) → `/notifications`, `/student/my-requests` | Quay lại tài khoản sinh viên, xem thông báo mới, vào **Yêu cầu phỏng vấn** thực hiện **Chấp nhận và chốt lịch** (hoặc test thao tác **Từ chối** kèm lý do bắt buộc). | Trạng thái yêu cầu cập nhật đúng nghiệp vụ và thông báo được ghi nhận. |
| **14:00 – 15:00** (1 phút) | **6. Tổng kết & Kiểm thử** | Tổng hợp kết quả | Nhắc lại các điểm đã hoàn thiện: UI/UX responsive `375px` & `1366px`, đồng bộ tiếng Việt có dấu, fix avatar fallback, bộ unit test & MockMvc test pass, và hướng phát triển tiếp theo. | Kết thúc gọn ghẽ, đúng mốc 15 phút, sẵn sàng phần hỏi – đáp (Q&A). |