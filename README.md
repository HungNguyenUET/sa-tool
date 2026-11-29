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
| `platform/event-contracts/` | Event payload dùng chung (Java records) | |
| `frontend/` | React SPA | 5173 (dev), 3000 (Docker) |
| `deploy/` | docker-compose, script khởi tạo PostgreSQL | |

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
./mvnw -pl services/content spring-boot:run
cd frontend && npm install && npm run dev
```

Reset dữ liệu local: `docker compose -f deploy/docker-compose.yml down -v`.

## Test

```bash
./mvnw verify            # cần Docker: test dùng Testcontainers (PostgreSQL, Kafka)
cd frontend && npm test
```

## Quy ước

- Mỗi service sở hữu database của mình; không đọc database của service khác.
- Event giữa service đi qua transactional outbox rồi Kafka (ADR-0006); consumer idempotent theo `eventId`.
- Thay đổi schema chỉ qua Flyway migration (`src/main/resources/db/migration`).
- Quyết định kiến trúc mới: thêm ADR trong `docs/adr/` theo `0000-template.md`.

Credentials trong compose là cho local dev, không dùng cho môi trường khác.
