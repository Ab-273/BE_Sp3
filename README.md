# BEJ Store — Backend Microservices (`BE_Sp3`)

Hệ thống Backend xây dựng theo kiến trúc **Microservices** (Java 21, Spring Boot 3.4.3, Spring Cloud Gateway), thiết kế theo mô hình **Database-per-Service (No-JOIN / No-FK)**, hỗ trợ **đa ngành hàng (thuộc tính biến thể động)**, tích hợp **Keycloak (OIDC/OAuth2)**, **Redis**, **Elasticsearch**, **RabbitMQ**, **Kafka (KRaft)** và **MinIO (S3)**.

---

## 1. Cấu Trúc Dự Án (Mono-repo Maven Multi-module)

```text
BE_Sp3/
├── pom.xml                          # Parent POM quản lý chung phiên bản thư viện (BOM)
├── Dockerfile                       # Multi-stage Dockerfile dùng chung cho cả 5 service (BuildKit cache locked)
├── docker-compose.yml               # Base Docker stack (full microservices + infra)
├── docker-compose.override.yml      # Local dev: tự động map port ra host (cấu hình trong .env)
├── docker-compose.dev.yml           # Hybrid dev: chỉ bật hạ tầng để debug service Java trên IDE
├── docker-compose.prod.yml          # Production override: restart policy, log rotation, Keycloak prod
├── .env.example                     # Mẫu biến môi trường (copy thành .env để chạy)
├── start.sh                         # Script khởi chạy / build / dừng / dọn cache 1 lệnh
├── infra/
│   ├── mysql/                       # Tự động chạy theo thứ tự 01 -> 05 khi khởi tạo MySQL lần đầu
│   │   ├── 01-init-databases.sql    # Tạo 5 schema: keycloak_db, bej_user_db, bej_product_db, bej_order_db, bej_staff_db
│   │   ├── 02-seed-user-db.sql      # Schema + dữ liệu mẫu user_profiles, user_addresses (khớp UUID Keycloak)
│   │   ├── 03-seed-product-db.sql   # Schema + dữ liệu mẫu đa ngành hàng (Điện tử, Thời trang, Gia dụng), SKU, tồn kho
│   │   ├── 04-seed-staff-db.sql     # Schema + dữ liệu mẫu phòng ban, nhân viên, ca làm, lịch, lương, task
│   │   └── 05-seed-order-db.sql     # Schema + dữ liệu mẫu đơn bán, đơn sửa chữa, repair_tickets, doanh thu ngày
│   └── keycloak/realm-export.json   # Tự import Realm "bej-store", Clients, Roles & Users mẫu (UUID cố định)
├── common-lib/                      # Thư viện dùng chung: ApiResponse, PageResponse, GlobalExceptionHandler,
│                                    # BaseErrorCode, KeycloakJwtAuthenticationConverter, SecurityUtils, Event DTOs
├── api-gateway/                     # (:8080) Routing /api/v1/**, CORS tập trung, Redis Rate Limiting,
│                                    # Correlation ID, chặn /internal/**, gộp Swagger UI
├── user-service/                    # (:8081) Hồ sơ người dùng, địa chỉ giao hàng, đồng bộ Keycloak Admin API,
│                                    # cache Redis, bắn event user.employee.created / user.profile.updated (RabbitMQ)
├── product-service/                 # (:8082) Danh mục đa cấp, thương hiệu, thuộc tính động, Product -> ProductSku
│                                    # (@Version chống oversell), upload ảnh MinIO, cache Redis, RabbitMQ Saga kho,
│                                    # đồng bộ Kafka -> Elasticsearch (bej_products) + Search/Suggest
├── order-service/                   # (:8083) Giỏ hàng Redis Hash, Idempotency Key, đơn bán lẻ & đơn sửa chữa,
│                                    # RabbitMQ Saga với product-service, Kafka cập nhật daily_revenue_stats
└── staff-service/                   # (:8084) Service mở rộng nhân sự: phòng ban, nhân viên (đồng bộ từ user-service),
                                     # ca làm, lịch làm việc, Task (tự tạo khi nhận repair.assigned), chấm công, lương
```

---

## 2. Yêu Cầu Môi Trường

- **Docker** (`>= 24.x`) và **Docker Compose v2** (`docker compose version`).
- Không cần cài Java, Maven, MySQL, Redis, Kafka hay Elasticsearch trên máy host — tất cả chạy hoàn toàn trong Docker.
- *(Nếu máy cài song song Docker Desktop và Docker Engine)*: đảm bảo context đang trỏ đúng daemon đang chạy:
  ```bash
  docker context use default
  ```

---

## 3. Hướng Dẫn Khởi Chạy (1 Lệnh Duy Nhất)

### 3.1. Chạy Full Stack ở Local
```bash
cd BE_Sp3
./start.sh
```
Lần chạy đầu tiên sẽ tự tạo `.env` từ `.env.example`, pull các image hạ tầng, build 5 microservice và khởi động toàn bộ hệ thống.

Các tùy chọn của `start.sh`:
| Lệnh | Tác dụng |
|---|---|
| `./start.sh` | Khởi động nhanh bằng các image đã build sẵn (**không build lại / không tải lại**) |
| `./start.sh --build` | Build lại các microservice sau khi sửa code Java rồi khởi động |
| `docker compose up -d --build product-service` | Chỉ build lại và khởi động lại **1 service** duy nhất |
| `./start.sh --stop` | Dừng toàn bộ containers (`docker compose down`) |
| `./start.sh --clean` | Dừng stack và dọn sạch Docker build cache + image rác để giải phóng ổ cứng |

### 3.2. Chế độ Hybrid Dev (Code & Debug trực tiếp trên IDE)
Chỉ bật hạ tầng (MySQL, Keycloak, Redis, RabbitMQ, Kafka, Elasticsearch, MinIO) trong Docker, còn service Java chạy bằng IntelliJ/Maven:
```bash
docker compose -f docker-compose.dev.yml up -d
```

<!-- ### 3.3. Triển khai lên Server (Production)
1. Copy `.env.example` thành `.env` và đổi domain, mật khẩu DB/Keycloak/Redis/RabbitMQ, `CORS_ALLOWED_ORIGINS`, `KEYCLOAK_ISSUER_URI`, `S3_ENDPOINT`/`S3_PUBLIC_URL`.
2. Chạy (không load `docker-compose.override.yml`, không expose các port nội bộ ra ngoài):
   ```bash
   docker compose -f docker-compose.yml -f docker-compose.prod.yml up -d --build
   ``` -->

---

## 4. Bảng Port, URL Truy Cập & Thông Tin Kết Nối (Local)

> Toàn bộ port host bên dưới đều có thể tùy chỉnh trong file `.env` để tránh trùng với các dự án khác trên máy.

| Thành phần | URL / Host (Local) | Port Host | Port Nội Bộ Docker | Tài khoản / Thông tin kết nối |
|---|---|---|---|---|
| **API Gateway & Swagger UI** | `http://localhost:8088/swagger-ui.html` | `8088` | `api-gateway:8080` | Điểm vào duy nhất cho mọi API `/api/v1/**` |
| **Keycloak Admin Console** | `http://localhost:8180` | `8180` | `keycloak:8080` | Admin: `admin` / `admin` • Realm: `bej-store` |
| **RabbitMQ Management UI** | `http://localhost:25673` | `25672` (AMQP)<br>`25673` (UI) | `rabbitmq:5672` | `guest` / `guest` |
| **MinIO Console (S3)** | `http://localhost:19001` | `19000` (API)<br>`19001` (UI) | `minio:9000` | `minioadmin` / `minioadmin` • Bucket: `bej-images` |
| **Elasticsearch** | `http://localhost:19200` | `19200` | `elasticsearch:9200` | Single-node, không mật khẩu ở local • Index: `bej_products` |
| **MySQL 8 (5 Databases)** | `localhost:13306` | `13306` | `mysql:3306` | `root` / `root` • DB: `keycloak_db`, `bej_user_db`, `bej_product_db`, `bej_order_db`, `bej_staff_db` |
| **Redis** | `localhost:16379` | `16379` | `redis:6379` | Không mật khẩu ở local |
| **Kafka (KRaft)** | `localhost:19092` | `19092` | `kafka:9092` | Không cần Zookeeper |
| **user-service** | *(qua Gateway)* | — | `user-service:8081` | DB: `bej_user_db` |
| **product-service** | *(qua Gateway)* | — | `product-service:8082` | DB: `bej_product_db` |
| **order-service** | *(qua Gateway)* | — | `order-service:8083` | DB: `bej_order_db` |
| **staff-service** | *(qua Gateway)* | — | `staff-service:8084` | DB: `bej_staff_db` |

---

## 5. Tài Khoản Mẫu & Cách Lấy JWT Token Từ Keycloak

Realm `bej-store` được tự động import sẵn 3 tài khoản test (mật khẩu chung: `123456`):

| Vai trò | Username (SĐT) | Mật khẩu | Quyền |
|---|---|---|---|
| **Admin** | `0900000001` | `123456` | Full quyền (`ADMIN`, `MANAGER`, `STAFF`, `CUSTOMER`, toàn bộ `*_MANAGE`, `REPORT_VIEW`) |
| **Staff** | `0900000002` | `123456` | `STAFF`, `CUSTOMER`, `REPAIR_PROCESS` |
| **Customer** | `0900000003` | `123456` | `CUSTOMER` |

### Lấy Access Token nhanh bằng `curl`
```bash
curl -s -X POST "http://localhost:8180/realms/bej-store/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "client_id=bej-web" \
  -d "grant_type=password" \
  -d "username=0900000001" \
  -d "password=123456" | jq -r '.access_token'
```
Sau đó gắn vào header khi gọi API qua Gateway (`http://localhost:8088`):
```http
Authorization: Bearer <ACCESS_TOKEN>
```

---

## 6. Danh Sách Nhóm API Chính (Qua API Gateway `:8088`)

| Service | Nhóm API | Endpoints tiêu biểu |
|---|---|---|
| **User** | Public / Profile | `POST /api/v1/users/register`, `GET/PUT /api/v1/users/me`, `GET/POST/DELETE /api/v1/users/me/addresses` |
| | Admin | `GET /api/v1/admin/users`, `POST /api/v1/admin/users/employees`, `PUT /api/v1/admin/users/{id}/roles`, `PATCH /api/v1/admin/users/{id}/status` |
| **Product** | Public & Search | `GET /api/v1/products`, `GET /api/v1/products/{id}`, `GET /api/v1/products/search` *(ES)*, `GET /api/v1/products/suggest` *(ES)*, `GET /api/v1/categories`, `GET /api/v1/categories/{id}/attributes`, `GET /api/v1/brands` |
| | Admin | `POST/PUT/DELETE /api/v1/admin/products`, `POST /api/v1/admin/products/upload-image` *(MinIO)*, `POST /api/v1/admin/categories`, `POST /api/v1/admin/brands`, `POST /api/v1/admin/attributes`, `POST /api/v1/admin/inventory/adjust` |
| **Order** | Customer | `GET/POST/PATCH/DELETE /api/v1/cart/items` *(Redis)*, `POST /api/v1/orders` *(hỗ trợ header `X-Idempotency-Key`)*, `GET /api/v1/orders/me`, `POST /api/v1/orders/me/{id}/cancel` |
| | Admin & Reports | `GET /api/v1/admin/orders`, `PATCH /api/v1/admin/orders/{id}/status`, `PATCH /api/v1/admin/repairs/{orderId}/assign`, `GET /api/v1/admin/reports/revenue`, `GET /api/v1/admin/reports/top-products` |
| **Staff** | Staff Self-service | `GET /api/v1/staff/me/schedules`, `GET /api/v1/staff/me/tasks`, `PATCH /api/v1/staff/me/tasks/{id}/status`, `POST /api/v1/staff/me/check-in`, `POST /api/v1/staff/me/check-out` |
| | Admin HR | `GET/POST /api/v1/admin/departments`, `GET/PUT /api/v1/admin/employees`, `PUT /api/v1/admin/employees/{id}/salary-config`, `GET/POST /api/v1/admin/shifts`, `GET/POST /api/v1/admin/schedules`, `POST /api/v1/admin/tasks` |

---

## 7. Message Queues & Đồng Bộ Dữ Liệu

- **RabbitMQ** (có sẵn Retry 3 lần + Dead Letter Queue `*.dlq`):
  - `order.created` → `product-service` trừ kho (`@Version`) → trả `inventory.reserved` / `inventory.rejected` về `order-service`.
  - `order.cancelled` → `product-service` hoàn tồn kho.
  - `user.employee.created` & `user.profile.updated` → `staff-service` tự tạo & cập nhật snapshot nhân viên.
  - `repair.assigned` → `staff-service` tự tạo `Task` sửa chữa cho kỹ thuật viên.
- **Kafka (KRaft)**:
  - `bej.events.product.synced` → đồng bộ Document phẳng sang Elasticsearch `bej_products`.
  - `bej.events.order.completed` → cập nhật bảng thống kê `daily_revenue_stats` & xóa cache báo cáo Redis.
  - `bej.events.inventory.audit` → lưu vết biến động tồn kho.

---

## 8. Xử Lý Sự Cố Thường Gặp

- **Kiểm tra trạng thái toàn bộ containers**:
  ```bash
  docker ps -a --filter "name=bej-"
  ```
- **Xem log 1 service cụ thể**:
  ```bash
  docker logs -f bej-product-service
  ```
- **Xung đột port trên máy local**: Đổi các biến `*_HOST_PORT` hoặc `GATEWAY_PORT` trong file `.env`, sau đó chạy lại `./start.sh`.
- **Thư mục lưu dữ liệu Volume (MySQL, Redis, RabbitMQ, Kafka, ES, MinIO)**:
  - Mặc định lưu ngay tại `BE_Sp3/.docker-data/` (cấu hình qua biến `DATA_DIR` trong `.env`, đã ignore trong `.gitignore`). Khi lên Server có thể đổi `DATA_DIR=/srv/bej-data`.
- **Reset sạch dữ liệu DB / Keycloak / Elasticsearch để import lại từ đầu**:
  ```bash
  docker compose down && sudo rm -rf .docker-data && ./start.sh
  ```
