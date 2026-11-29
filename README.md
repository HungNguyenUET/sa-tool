# SA Tool

Nền tảng hỗ trợ thiết kế, chia sẻ và quản lý kiến trúc hệ thống. Giai đoạn 1 là blog kiến trúc đa ngôn ngữ.

Tài liệu thiết kế: xem `docs/adr/` (ADR-0001 đến ADR-0007).

## Kiến trúc

```mermaid
flowchart LR
    browser[Browser] --> web[web: Nginx + React SPA]
    web -- /api --> gw[gateway: Spring Cloud Gateway]
    gw --> identity[identity-service]
    gw --> content[content-service]
    gw --> media[media-service]
    gw --> discovery[discovery-service]
    identity --> idb[(identity_db)]
    content --> cdb[(content_db)]
    media --> mdb[(media_db)]
    media --> s3[(S3: SeaweedFS)]
    discovery --> ddb[(discovery_db)]
    content -- outbox relay --> kafka{{Kafka}}
    kafka -- consume --> discovery
```

| Thư mục | Nội dung | Port (local) |
|---|---|---|
| `gateway/` | Spring Cloud Gateway, route `/api/v1/{service}/**` | 8080 |
| `services/identity/` | Author, login, cấp JWT | 8081 |
| `services/content/` | Post, bản dịch, tag, series, outbox | 8082 |
| `services/media/` | Metadata ảnh, file trên S3 | 8083 |
| `services/discovery/` | Read model public, full-text search | 8084 |
| `contracts/events/` | JSON Schema của event giữa service (contract, không phải code dùng chung) | |
| `frontend/` | React SPA | 5173 (dev), 3000 (Docker) |
| `deploy/` | docker-compose, script khởi tạo PostgreSQL | |

Mỗi service và gateway là một Maven project độc lập: parent `spring-boot-starter-parent`, `mvnw`, `Dockerfile` riêng, version riêng (ADR-0008). Không có root pom và không có thư viện Java dùng chung.

Stack: Java 25, Spring Boot 4.2.0, Spring Cloud 2026.0.0, PostgreSQL 17, Kafka 4.4.0 (KRaft), React 19, Vite 8.

## Yêu cầu

- JDK 25
- Node.js 24
- Docker Desktop (Compose v2)

## Chạy

Toàn bộ hệ thống trong Docker:

```bash
docker compose -f deploy/docker-compose.yml up -d --build
# web:      http://localhost:3000
# gateway:  http://localhost:8080/actuator/health
```

Chỉ chạy hạ tầng, service chạy từ IDE (cấu hình mặc định trỏ vào localhost):

```bash
docker compose -f deploy/docker-compose.yml up -d postgres kafka s3
cd services/content && ./mvnw spring-boot:run   # Windows: mvnw.cmd spring-boot:run
cd frontend && npm install && npm run dev
```

## Viết bài

1. Mở http://localhost:3000/admin (dev: http://localhost:5173/admin), bấm **Bài mới**.
2. Nhập tiêu đề, tags, nội dung Markdown. Diagram dùng khối ` ```mermaid `, xem trước ngay bên phải.
3. Bấm **Lưu** (bài ở trạng thái Nháp), rồi **Đăng bài**. Sau 1 đến 2 giây bài xuất hiện ở `/vi`.
4. Thêm bản tiếng Anh: trong trang sửa bài, bấm `en +`.

Luồng dữ liệu: content-service ghi bài và event vào outbox trong cùng transaction, relay đẩy sang Kafka, discovery-service cập nhật read model mà trang public đọc.

> Trang `/admin` và API `/api/v1/content/admin/**` **chưa có đăng nhập**. Chỉ chạy trên máy local cho tới khi có identity + JWT (ADR-0002).

| API | Mô tả |
|---|---|
| `POST /api/v1/content/admin/posts` | Tạo bài (mặc định locale `vi`) |
| `PUT /api/v1/content/admin/posts/{id}/translations/{locale}` | Sửa hoặc thêm bản dịch |
| `POST /api/v1/content/admin/posts/{id}/translations/{locale}/publish` | Đăng (hoặc `/unpublish` để gỡ) |
| `GET /api/v1/discovery/posts?locale=vi&q=&tag=` | Danh sách public, search không dấu |
| `GET /api/v1/discovery/posts/{locale}/{slug}` | Chi tiết bài |

Reset dữ liệu local: `docker compose -f deploy/docker-compose.yml down -v`.

## Test

Mỗi project test riêng (cần Docker vì test dùng Testcontainers với PostgreSQL, Kafka):

```bash
cd services/content && ./mvnw verify
cd gateway && ./mvnw verify
cd frontend && npm test
```

Build image của một service: `docker build -t sa-tool/content-service services/content`.

## Quy ước

- Mỗi service sở hữu database của mình; không đọc database của service khác.
- Event giữa service đi qua transactional outbox rồi Kafka (ADR-0006); consumer idempotent theo `eventId`.
- Producer sở hữu event và JSON Schema trong `contracts/events/`; consumer tự khai báo DTO của mình, bỏ qua field lạ (tolerant reader). Đổi contract phải backward compatible.
- Thay đổi schema chỉ qua Flyway migration (`src/main/resources/db/migration`).
- Quyết định kiến trúc mới: thêm ADR trong `docs/adr/` theo `0000-template.md`.

Credentials trong compose là cho local dev, không dùng cho môi trường khác.
