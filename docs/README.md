# TalentLink

Nền tảng kết nối sinh viên và đối tác tuyển dụng xây dựng trên **Spring Boot**, **Spring Security**, **Thymeleaf**, **Bootstrap 5** và **Flyway**, kết hợp **Partner REST API** có tài liệu tương tác qua **Swagger UI**.

## Tính năng chính

* **Quản lý hồ sơ sinh viên (`/me/profile`, `/student/**`)**:
  * Cập nhật thông tin cá nhân, ảnh đại diện (JPG/PNG), học vấn, kỹ năng (thang đánh giá `1–5` theo nhóm), dự án cá nhân và chứng chỉ minh chứng.
  * Theo dõi lượt đối tác xem hồ sơ công khai và phản hồi yêu cầu phỏng vấn được chuyển đến (`/student/my-requests`).
* **Luồng Đối tác tuyển dụng (`/partner/**`)**:
  * Xem danh sách hồ sơ sinh viên công khai (`PUBLIC`) và chi tiết hồ sơ ứng viên.
  * Quản lý danh sách ứng viên quan tâm (**Shortlist**) và gửi **Yêu cầu phỏng vấn** (`partner_requests`).
* **Quản trị hệ thống (`/admin/**`)**:
  * Xem thống kê tổng quan, quản lý tài khoản, danh mục kỹ năng, xét duyệt hồ sơ sinh viên và điều phối/xử lý yêu cầu phỏng vấn từ đối tác.
* **Partner REST API & Swagger UI**:
  * Truy vấn danh sách ứng viên công khai qua `GET /api/candidates` với xác thực bằng header `X-API-Key`.
  * Tài liệu API tương tác tại `/swagger-ui/index.html`.

## Công nghệ sử dụng

* **Backend**: Java, Spring Boot, Spring Web, Spring Security, Spring Data JPA
* **Database & Migration**: Relational DB + **Flyway** (`V1` đến `V16`, bao gồm dữ liệu seed `V2`, chuẩn hóa thang kỹ năng `1..5` ở `V8`, `partner_shortlists` ở `V15` và `partner_requests` ở `V16`)
* **Frontend**: Thymeleaf, Bootstrap 5.3.3, JavaScript
* **API Documentation**: OpenAPI / Swagger UI

## Chạy ứng dụng ở môi trường `dev`

1. **Cấu hình môi trường `dev`**:
  * Kích hoạt profile `dev` (`--spring.profiles.active=dev` hoặc `SPRING_PROFILES_ACTIVE=dev`).
  * Đảm bảo cơ sở dữ liệu đã khởi tạo và cấu hình kết nối DB trong `application-dev.properties` / `application-dev.yml` khớp với môi trường local của bạn.
2. **Khởi chạy ứng dụng**:

```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

*(Hoặc chạy trực tiếp class main của ứng dụng trong IDE với VM option / active profile `dev`).*

3. **Truy cập ứng dụng và Swagger UI**:
  * Giao diện web: `http://localhost:8080`
  * Swagger UI: `http://localhost:8080/swagger-ui/index.html`

## Kiểm thử Partner REST API (`GET /api/candidates`)

* **Endpoint**: `GET /api/candidates`
* **Header xác thực**: `X-API-Key`
* **API key mẫu môi trường `dev`**: `tlk-partner-dev-key-123`

### Ví dụ gọi bằng `curl`

```bash
# Hợp lệ (200 OK)
curl -i -H "X-API-Key: tlk-partner-dev-key-123" "http://localhost:8080/api/candidates?page=0&size=5"

# Thiếu hoặc sai API key (401 Unauthorized)
curl -i "http://localhost:8080/api/candidates"
curl -i -H "X-API-Key: invalid-key" "http://localhost:8080/api/candidates"
```

### Kiểm thử trên Swagger UI

1. Mở `http://localhost:8080/swagger-ui/index.html`.
2. Chọn **Authorize** (hoặc nhập trực tiếp header `X-API-Key` trên endpoint `GET /api/candidates`) với giá trị `tlk-partner-dev-key-123`.
3. Nhấn **Try it out** -> **Execute** và kiểm tra mã trạng thái `200 OK` cùng cấu trúc phân trang (`content`, `totalElements`, `totalPages`).

## Ảnh chụp màn hình minh họa

* ![Đăng nhập hệ thống](docs/screenshots/01-login.png)
* ![Quản trị hệ thống và thống kê](docs/screenshots/02-admin-dashboard-users.png)
* ![Quản lý hồ sơ sinh viên 01](docs/screenshots/03-student-profile-01.png)
* ![Quản lý hồ sơ sinh viên 02](docs/screenshots/03-student-profile-02.png)
* ![Danh sách hồ sơ sinh viên công khai](docs/screenshots/04-candidates-filter.png)
* ![Swagger UI gọi GET /api/candidates thành công 200 OK](docs/screenshots/05-swagger-candidates-200.png)
* ![Kiểm thử thiếu hoặc sai API key trả về 401](docs/screenshots/06-swagger-unauthorized-401.png)