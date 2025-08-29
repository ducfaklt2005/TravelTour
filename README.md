# Travel Tour — Hệ thống Đặt Tour Du Lịch & Điều Hành

Ứng dụng web đặt tour du lịch Việt Nam và quản trị vận hành, xây dựng bằng **Spring Boot 3.5 (Java 21)**, **PostgreSQL**, **Redis**, **RabbitMQ** và giao diện **HTML5 / CSS3 (Bootstrap 5) / Vanilla JavaScript** tích hợp sẵn trong ứng dụng.

## Tính năng chính
- **Cổng khách hàng:** Tìm kiếm & lọc tour theo từ khóa, điểm đến, loại hình, mức giá; xem lịch trình từng ngày, chọn đợt khởi hành (`TourSlot`) với sơ đồ chỗ trống thời gian thực (đồng bộ Redis), áp mã ưu đãi (`Promotion`).
- **Quy trình đặt chỗ & thanh toán:** Giữ ghế tạm thời trên Redis → nhập danh sách hành khách → chọn phương thức thanh toán (VNPay QR, MoMo, VietQR, Tiền mặt) → xuất Hóa đơn & Vé điện tử kèm mã QR (hỗ trợ in trực tiếp).
- **Tài khoản & bảo mật JWT:** Đăng ký, đăng nhập, quản lý hồ sơ và theo dõi đơn đặt chỗ cá nhân.
- **Cổng quản trị (`ADMIN` / `EMPLOYEE`):** Theo dõi doanh thu, đơn đặt chỗ, mở lịch khởi hành mới, quản lý tour, điểm đến, địa điểm, danh mục, khuyến mãi, người dùng và nhật ký hệ thống (`AuditLog`).

## Yêu cầu môi trường
- **Java 21** (JDK 21)
- **Docker Desktop** (để chạy PostgreSQL, Redis, RabbitMQ)

## Hướng dẫn chạy nhanh (sau khi `git clone`)

1. **Khởi chạy PostgreSQL, Redis và RabbitMQ bằng Docker Compose:**
   ```bash
   docker compose -f DockerCompose/docker-compose.yaml up -d
   ```

2. **Chạy ứng dụng Spring Boot:**
   - Trên Windows:
     ```powershell
     .\gradlew.bat bootRun
     ```
   - Trên macOS / Linux:
     ```bash
     ./gradlew bootRun
     ```

3. **Truy cập hệ thống:**
   - **Website Travel Tour:** http://localhost:8081
   - **Swagger API Docs:** http://localhost:8081/swagger-ui/index.html
   - **RabbitMQ Management:** http://localhost:15672 (`concac` / `concac123`)

> Lần khởi động đầu tiên, hệ thống tự động tạo cấu trúc bảng và nạp sẵn **10 hành trình Việt Nam mẫu**, 6 danh mục, 6 điểm đến, 20 đợt khởi hành cùng sơ đồ ghế, 4 mã ưu đãi (`LUHANH10`, `HE2026`, `VIP20`, `KHAMPHA12`) và 1 đơn mẫu đã thanh toán kèm hóa đơn & vé điện tử.

## Tài khoản mặc định
| Vai trò | Tên đăng nhập | Mật khẩu |
|---|---|---|
| Quản trị viên (`ADMIN`) | `admin` | `Admin123@` |
| Khách hàng mẫu (`USER`) | `khachhang` | `Travel123@` |
| Hướng dẫn viên (`TOUR_GUIDE`) | `huongdanvien` | `Guide123@` |

## Kiểm thử API bằng Postman
Import trực tiếp file [TravelTour2.postman_collection.json](./TravelTour2.postman_collection.json) vào Postman, chạy request **1. Đăng nhập Admin** (tự động lưu JWT token), sau đó gửi các request thêm Tour / Lịch khởi hành / Điểm đến / Mã ưu đãi.
