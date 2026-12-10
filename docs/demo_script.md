# TalentLink — Tài liệu hướng dẫn & Kịch bản Demo bảo vệ (`T4E79FE`)

## 1. Giới thiệu tổng quan
**TalentLink** là nền tảng kết nối **Sinh viên (`STUDENT`)**, **Đối tác tuyển dụng (`PARTNER`)** và **Quản trị viên (`ADMIN`)** xây dựng trên **Spring Boot**, **Spring Security**, **Thymeleaf**, **Bootstrap 5.3.3** và **Flyway** (`V1`–`V16`), đi kèm **Partner REST API** xác thực qua header `X-API-Key` và tài liệu tương tác trên **Swagger UI**.

Hệ thống hỗ trợ:
* **Sinh viên (`/me/profile`, `/student/**`)**: Quản lý hồ sơ cá nhân, ảnh đại diện (JPG/PNG), học vấn, kỹ năng (`1..5` theo nhóm), dự án, chứng chỉ; theo dõi lượt xem hồ sơ công khai và phản hồi yêu cầu phỏng vấn.
* **Đối tác tuyển dụng (`/partner/**` & `/api/candidates`)**: Tìm kiếm/lọc hồ sơ ứng viên công khai (`PUBLIC`), xem chi tiết ứng viên, quản lý **Shortlist** (`partner_shortlists`), gửi **Yêu cầu phỏng vấn** (`partner_requests`), hoặc truy vấn qua REST API có `X-API-Key`.
* **Quản trị viên (`/admin/**`)**: Xét duyệt hồ sơ sinh viên, quản lý tài khoản và danh mục kỹ năng, điều phối/xử lý yêu cầu phỏng vấn từ đối tác và theo dõi dashboard thống kê.

---

## 2. Yêu cầu cài đặt
* **JDK**: Java 17 trở lên (khuyến nghị Java 21).
* **Build tool**: Maven Wrapper (`./mvnw` / `.\mvnw.cmd`) hoặc Gradle Wrapper (`./gradlew` / `.\gradlew.bat`) tùy cấu hình build của dự án.
* **Cơ sở dữ liệu**: Cơ sở dữ liệu quan hệ tương thích cấu hình `spring.datasource.*` và **Flyway** (`V1` đến `V16`).
* **Trình duyệt & công cụ kiểm thử API**: Chrome / Edge / Firefox (kiểm tra viewport `1366px` và `375px`), Swagger UI (`/swagger-ui/index.html`) hoặc `curl` / Postman.

---

## 3. Cách chạy ứng dụng & kiểm thử

### 3.1. Cấu hình môi trường & cơ sở dữ liệu
1. Khởi động dịch vụ cơ sở dữ liệu và tạo database cho TalentLink.
2. Kiểm tra cấu hình DB, cổng chạy (`8080`), profile `dev` và cấu hình Partner API Key trong `application-dev.properties` / `application-dev.yml`.
3. Chạy ứng dụng để Flyway tự động áp dụng migration `V1`–`V16` và nạp dữ liệu mẫu/demo (xem mục **6. Dữ liệu demo đồng bộ**).

### 3.2. Khởi chạy ứng dụng (môi trường `dev`)
* **Maven**:
  ```bash
  ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
  ```
* **Gradle (nếu dự án dùng Gradle)**:
    * Windows: `.\gradlew.bat bootRun --args='--spring.profiles.active=dev'`
    * Linux / macOS: `./gradlew bootRun --args='--spring.profiles.active=dev'`

Sau khi khởi động thành công:
* Giao diện web: `http://localhost:8080/`
* Trang đăng nhập: `http://localhost:8080/login`
* Swagger UI: `http://localhost:8080/swagger-ui/index.html`

### 3.3. Chạy kiểm thử tự động & Partner REST API
* **Chạy test tự động**:
  ```bash
  ./mvnw test
  ```
* **Kiểm thử `GET /api/candidates` bằng `curl` (ví dụ môi trường `dev`)**:
  ```bash
  # Hợp lệ (200 OK)
  curl -i -H "X-API-Key: tlk-partner-dev-key-123" "http://localhost:8080/api/candidates?page=0&size=5"

  # Thiếu hoặc sai API key (401 Unauthorized)
  curl -i "http://localhost:8080/api/candidates"
  curl -i -H "X-API-Key: invalid-key" "http://localhost:8080/api/candidates"
  ```

---

## 4. Tài khoản mẫu từng vai trò & API Key `dev`
> **Lưu ý:** Đối chiếu `role_id` / trạng thái tài khoản trong DB và đảm bảo key `dev` trong cấu hình trỏ tới tài khoản có `ROLE_PARTNER` khi test API `200 OK`.

| Vai trò / Kênh | Thông tin đăng nhập / Key | Mật khẩu / Giá trị mẫu | Vai trò trong buổi demo |
| :--- | :--- | :--- | :--- |
| **Quản trị viên (`ADMIN`)** | `abby.admin@talentlink.local` | `Admin@123` | Duyệt hồ sơ chờ duyệt, quản lý tài khoản/kỹ năng, chuyển tiếp yêu cầu phỏng vấn, xem thống kê |
| **Đối tác (`PARTNER`)** | `bobby.partner@talentlink.local` | `Partner@123` | Tìm kiếm/lọc ứng viên `PUBLIC`, xem chi tiết, quản lý shortlist, gửi yêu cầu phỏng vấn |
| **Sinh viên (`STUDENT`)** | `ethan.student@talentlink.local` | `Student@123` | Cập nhật hồ sơ cá nhân, học vấn, kỹ năng, dự án, chứng chỉ; phản hồi yêu cầu phỏng vấn |
| **Partner REST API (`dev`)** | Header `X-API-Key` | `tlk-partner-dev-key-123` | Gọi `GET /api/candidates` trên Swagger UI / `curl` (`200 OK` khi hợp lệ, `401` khi thiếu/sai key) |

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
Dữ liệu dưới đây được sắp xếp theo từng luồng nghiệp vụ để thao tác liền mạch trong 15 phút mà không bị thiếu dữ liệu nền:

* **Tài khoản người dùng (`users`)**:
    * **Admin**: `abby.admin@talentlink.local` (*Abby Vance*, active).
    * **Đối tác**: `bobby.partner@talentlink.local` (*Bobby Mercer* — *MerceTech Solutions*, active), `cody.partner@talentlink.local` (*Cody Sterling* — *Sterling Digital*, active), `daisy.partner@talentlink.local` (*Daisy Brooks* — *Brooks Labs*, active).
    * **Sinh viên**: `ethan.student@talentlink.local` (*Ethan Carter*, `PUBLIC`, Backend Java / Spring Boot, TP. Hồ Chí Minh), `fiona.student@talentlink.local` (*Fiona Gallagher*, `PUBLIC`, Frontend React / CSS3, TP. Hồ Chí Minh), `george.student@talentlink.local` (*George Miller*, `PENDING_REVIEW`, Fullstack / Java, Hà Nội — dùng để Admin duyệt trực tiếp), `hannah.student@talentlink.local` (*Hannah Abbott*, `PUBLIC`, Data / Python, Đà Nẵng), `isaac.student@talentlink.local` (*Isaac Bennett*, `PRIVATE` / `REJECTED`, QA).
* **Kỹ năng (`1..5`)**:
    * *Ethan Carter*: `Java` (4/5), `Spring Boot` (4/5), `PostgreSQL` (3/5).
    * *Fiona Gallagher*: `React` (4/5), `CSS3` (3/5).
    * *George Miller*: `Java` (3/5), `Docker` (3/5).
* **Shortlist & Yêu cầu phỏng vấn (`partner_shortlists`, `partner_requests`)**:
    * *Bobby Mercer* có sẵn *Fiona Gallagher* trong shortlist kèm ghi chú `"Phù hợp vị trí Frontend Junior"`.
    * Yêu cầu #1: *Bobby Mercer* mời vị trí `"Lập trình viên Backend Java"` cho *Ethan Carter* (trạng thái `FORWARDED`, sẵn sàng để sinh viên phản hồi chấp nhận/chốt lịch hoặc từ chối).
    * Yêu cầu #2: *Cody Sterling* mời vị trí `"Frontend Developer"` cho *Fiona Gallagher* (trạng thái `PENDING`, sẵn sàng để Admin chuyển tiếp).

---

## 7. Kịch bản Demo 15 phút cho buổi bảo vệ

| Mốc thời gian | Bước & Thời lượng | Màn hình / Vai trò | Thao tác thực tế & Ý cần nói khi trình bày | Kết quả cần đạt |
| :--- | :--- | :--- | :--- | :--- |
| **00:00 – 02:00** | **1. Tổng quan & Bảo mật** (2 phút) | `/` → `/login` & kiểm tra quyền truy cập | Giới thiệu bài toán kết nối **Sinh viên – Đối tác – Quản trị**, layout thống nhất Thymeleaf + Bootstrap 5.3.3, responsive `375px` & `1366px`, trang lỗi `403/404/500` không trùng footer và cơ chế phân quyền theo vai trò. | Nắm rõ kiến trúc 3 vai trò, UI đồng nhất và luồng bảo mật. |
| **02:00 – 05:30** | **2. Luồng Sinh viên** (3.5 phút) | **Student** (`ethan.student@talentlink.local`) → `/me/profile`, `/student/skills`, `/student/my-projects`, `/student/my-certificates` | Đăng nhập tài khoản sinh viên; trình bày hồ sơ cá nhân, avatar + fallback chữ cái đầu, học vấn, kỹ năng (`1..5`), dự án, chứng chỉ và footer trọn vẹn; cập nhật thử một trường thông tin và lưu. | Dữ liệu cập nhật thành công, render trọn vẹn không lỗi chunked/SpEL. |
| **05:30 – 09:00** | **3. Luồng Đối tác: Tìm kiếm, Shortlist & Mời phỏng vấn** (3.5 phút) | **Partner** (`bobby.partner@talentlink.local`) → `/partner/candidates`, `/partner/shortlist`, `/partner/requests` | Lọc ứng viên công khai theo từ khóa/địa điểm/kỹ năng & mức tối thiểu; mở chi tiết *Ethan Carter*; thêm *Ethan* vào shortlist & cập nhật ghi chú; gửi yêu cầu phỏng vấn mới và kiểm tra danh sách yêu cầu. | Lọc đúng ứng viên `PUBLIC`, shortlist lưu ghi chú, yêu cầu phỏng vấn tạo thành công. |
| **09:00 – 11:30** | **4. Luồng Quản trị: Duyệt hồ sơ & Điều phối yêu cầu** (2.5 phút) | **Admin** (`abby.admin@talentlink.local`) → `/admin/reviews`, `/admin/partner-requests`, `/admin` | Vào hàng chờ duyệt phê duyệt hồ sơ *George Miller* (`PENDING_REVIEW`) -> `PUBLIC`; vào quản lý yêu cầu phỏng vấn chuyển tiếp yêu cầu sang trạng thái `FORWARDED`; lướt qua dashboard thống kê. | Hồ sơ chuyển `PUBLIC`, yêu cầu chuyển `FORWARDED`, thống kê cập nhật. |
| **11:30 – 13:00** | **5. Sinh viên phản hồi lời mời phỏng vấn** (1.5 phút) | **Student** (`ethan.student@talentlink.local`) → `/student/my-requests` | Quay lại tài khoản sinh viên, mở danh sách yêu cầu phỏng vấn đã được chuyển tiếp và thực hiện **Chấp nhận / chốt lịch** (hoặc minh họa **Từ chối** kèm lý do). | Trạng thái yêu cầu phỏng vấn cập nhật đúng luồng nghiệp vụ. |
| **13:00 – 14:30** | **6. Kiểm thử Partner REST API trên Swagger UI** (1.5 phút) | `/swagger-ui/index.html` (`GET /api/candidates`) | Minh họa gọi `GET /api/candidates` **không có** `X-API-Key` -> trả `401 Unauthorized`; sau đó nhập `X-API-Key` hợp lệ (`tlk-partner-dev-key-123` ở `dev`) -> trả `200 OK` kèm JSON phân trang. | Chứng minh rõ cả luồng từ chối `401` và luồng truy vấn thành công `200 OK`. |
| **14:30 – 15:00** | **7. Tổng kết & Sẵn sàng Q&A** (0.5 phút) | Tổng hợp | Chốt lại các hạng mục đã hoàn thiện (UI/UX đồng bộ, fix lỗi render & lỗi 401 API, `README.md` + bộ ảnh minh họa, test pass) và mở phần hỏi đáp với hội đồng. | Kết thúc đúng mốc 15 phút, sẵn sàng trả lời câu hỏi bảo vệ. |

### Mẹo nhỏ để buổi demo 15 phút chạy mượt
* **Mở sẵn 2 tab/cửa sổ trình duyệt** (hoặc dùng chế độ ẩn danh cho một vai trò) để chuyển đổi giữa **Student**, **Partner**, **Admin** và **Swagger UI** nhanh, tránh mất thời gian đăng nhập – đăng xuất nhiều lần.
* **Chốt dữ liệu test trước giờ demo 10 phút** bằng cách chạy lại đúng kịch bản trên một lượt để đảm bảo trạng thái của *Ethan Carter*, *Fiona Gallagher* và *George Miller* nằm ở đúng điểm xuất phát.