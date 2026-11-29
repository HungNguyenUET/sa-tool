# ADR-0008: Mỗi service là một Maven project độc lập

- Trạng thái: Accepted
- Ngày: 2026-11-29

## Bối cảnh
Bản scaffold đầu dùng Maven multi-module: root pom làm parent cho mọi service, cộng module dùng chung `platform/event-contracts`.
Cách đó tạo coupling lúc build: đổi root pom hay contract là build lại mọi service, và service không thể có version Spring Boot riêng.

## Quyết định
- Mỗi service và gateway là một Maven project độc lập: parent `spring-boot-starter-parent`, `mvnw`, `Dockerfile`, version riêng. Build context Docker là folder của service.
- Không có root pom, không có thư viện Java dùng chung giữa service.
- Event contract được mô tả bằng JSON Schema trong `contracts/events/`, producer sở hữu. Mỗi service tự khai báo DTO; consumer là tolerant reader.

## Phương án đã cân nhắc
| Phương án | Ưu | Nhược |
|---|---|---|
| Project độc lập (chọn) | Build, release, nâng version từng service riêng; sát cách tách repo sau này | Lặp cấu hình pom; nâng Spring Boot phải sửa nhiều chỗ |
| Multi-module + parent chung | Một lệnh build cả hệ thống, version đồng bộ | Coupling build, khó release độc lập |
| Thư viện event dùng chung (jar) | Type-safe giữa producer và consumer | Coupling version, đổi event là release lại mọi consumer |

## Hệ quả
- Nâng version Spring Boot làm từng service; có thể dùng Renovate hoặc Dependabot để tự mở PR.
- Cần contract test (ví dụ validate payload theo JSON Schema ở phía producer) để bù cho việc không còn type chung.
- Repo vẫn là monorepo cho tiện, nhưng có thể tách mỗi service ra repo riêng mà không sửa build.
