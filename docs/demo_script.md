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

| Vai trò | Email đăng nhập | Mật khẩu mẫu | Ghi chú sử dụng trong demo |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (Admin)** | `abby.admin@talentlink.local` | `Admin@123` | Duyệt hồ sơ chờ duyệt, quản lý tài khoản, danh mục kỹ năng, chuyển yêu cầu phỏng vấn, xem dashboard thống kê |
| **Đối tác (Partner)** | `cody.partner@talentlink.localv` | `Partner@123` | Tìm kiếm/lọc ứng viên công khai, xem chi tiết hồ sơ, thao tác shortlist & ghi chú, gửi yêu cầu phỏng vấn |
| **Sinh viên (Student)** | `fiona.student@talentlink.local` | `Student@123` | Cập nhật hồ sơ cá nhân, học vấn, kỹ năng, dự án, chứng chỉ; tiếp nhận và phản hồi yêu cầu phỏng vấn |

---

## 5. Ảnh chụp các màn hình chính (`localhost`)
Toàn bộ ảnh chụp màn hình thực tế từ `localhost` được lưu tại `docs/screenshots/` và đồng bộ với `README.md`:

1. **`docs/screenshots/01-login.png` — Đăng nhập hệ thống (`/login`)**
    * Minh họa giao diện đăng nhập tiếng Việt có dấu, nút **Hiện/Ẩn** mật khẩu, tùy chọn **Ghi nhớ đăng nhập** và các liên kết **Quên mật khẩu?** / **Đăng ký ngay**[cite: 8].
2. **`docs/screenshots/02-admin-dashboard-users.png` — Quản trị hệ thống và thống kê (`/admin`)**
    * Minh họa dashboard thống kê tổng quan của Admin (`abby.admin@talentlink.local`) gồm 4 biểu đồ: *Hồ sơ theo trạng thái (`PRIVATE` / `PUBLIC`)*, *Top 10 kỹ năng phổ biến*, *Yêu cầu phỏng vấn theo trạng thái* và *Đăng ký mới 30 ngày gần nhất*[cite: 9].
3. **`docs/screenshots/03-student-profile-01.png` — Quản lý hồ sơ sinh viên — Phần thông tin cá nhân (`/me/profile`)**
    * Minh họa thanh điều hướng sinh viên (`fiona.student@talentlink.local`), bộ đếm *Lượt đối tác xem hồ sơ công khai*, form cập nhật họ tên, số điện thoại, ngày sinh, vị trí/nơi làm việc mong muốn và giới thiệu bản thân[cite: 12].
4. **`docs/screenshots/03-student-profile-02.png` — Quản lý hồ sơ sinh viên — Ảnh đại diện, Học vấn & Kỹ năng (`/me/profile`)**
    * Minh họa khu vực tải ảnh đại diện (JPG/PNG, tối đa 2MB) kèm avatar fallback chữ cái đầu (`F`), khối **Học vấn** và danh sách **Kỹ năng** phân nhóm (`FRONTEND`) theo thang mức `1..5` (`Bootstrap 3/5`, `CSS3 5/5`, `HTML5 5/5`, `JavaScript 3/5`)[cite: 13].
5. **`docs/screenshots/04-candidates-filter.png` — Danh sách hồ sơ sinh viên công khai (`/partner/candidates`)**
    * Minh họa luồng Đối tác (`cody.partner@talentlink.local`) lọc ứng viên theo kỹ năng (`CSS3`, mức tối thiểu `1`), hiển thị thẻ ứng viên *Fiona Gallagher* kèm mức độ hoàn thiện hồ sơ (`45%`) và phân trang[cite: 11].
6. **`docs/screenshots/05-swagger-candidates-200.png` — Swagger UI gọi `GET /api/candidates` thành công (`200 OK`)**
    * Minh họa kiểm thử REST API với header `X-API-Key: tlk-partner-dev-key-123` (`keyword=fiona&sort=newest&page=0&size=5`), trả về mã `200` cùng dữ liệu JSON phân trang của ứng viên *Fiona Gallagher*[cite: 10].
7. **`docs/screenshots/06-swagger-unauthorized-401.png` — Kiểm thử sai API key trên Swagger UI (`401 Unauthorized`)**
    * Minh họa cơ chế bảo mật từ chối request khi `X-API-Key` không hợp lệ (`asad`), trả về mã `401` kèm thông báo JSON `{"error": "Unauthorized", "message": "API key không hợp lệ."}`[cite: 7].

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