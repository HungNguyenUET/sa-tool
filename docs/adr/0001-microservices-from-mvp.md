# ADR-0001: Microservices ngay từ MVP

- Trạng thái: Accepted
- Ngày: 2026-11-29

## Bối cảnh
SA Tool bắt đầu bằng một blog kiến trúc (MVP), hướng tới công cụ nội bộ rồi SaaS multi-tenant. Team gồm 2 người. Mục tiêu phụ là học và trình diễn kiến trúc phân tán.

## Quyết định
Mỗi bounded context là một Spring Boot service riêng với database riêng:
`identity`, `content`, `media`, `discovery`. Truy cập từ bên ngoài đi qua một API Gateway (Spring Cloud Gateway).
Service không đọc database của service khác; dữ liệu chia sẻ qua REST hoặc event (ADR-0006).

## Phương án đã cân nhắc
| Phương án | Ưu | Nhược |
|---|---|---|
| Modular monolith (Spring Modulith) | Ít vận hành, refactor boundary rẻ | Phải tách sau; ít giá trị học tập phân tán |
| Microservices ngay (chọn) | Boundary ép cứng, deploy/scale độc lập, sát mục tiêu SaaS | Nhiều container, eventual consistency, cần tracing, sửa boundary sai tốn hơn |

## Hệ quả
- Observability (tracing, log có `traceId`) là yêu cầu của MVP, không phải tính năng sau.
- Local chạy 1 PostgreSQL instance với 4 database + 4 role tách biệt; production có thể tách instance mà không đổi code.
- Contract giữa service (API, event) cần test riêng.
