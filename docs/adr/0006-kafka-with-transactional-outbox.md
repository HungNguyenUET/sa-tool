# ADR-0006: Kafka + transactional outbox cho event giữa service

- Trạng thái: Accepted
- Ngày: 2026-11-29

## Bối cảnh
`content` cần báo cho `discovery` khi bản dịch được publish/unpublish. Trước mắt volume rất nhỏ, nhưng roadmap có thêm consumer (analytics, notification, LLM pipeline) và nhu cầu dựng lại read model.

## Quyết định
- Kafka (KRaft, 1 broker khi local). Topic theo aggregate, ví dụ `content.post.events.v1`; partition key = `postId` để giữ thứ tự theo bài.
- Producer ghi event vào bảng `outbox_event` trong cùng transaction với thay đổi dữ liệu; relay đẩy sang Kafka. Không gửi Kafka trực tiếp trong transaction nghiệp vụ.
- Consumer idempotent theo `eventId` (bảng `processed_event`). Lỗi xử lý: retry có backoff rồi chuyển sang dead-letter topic (`<topic>.dlt`) bằng `DefaultErrorHandler` + `DeadLetterPublishingRecoverer` của Spring Kafka.
- Contract của event là JSON Schema trong `contracts/events/`, do producer sở hữu. Mỗi service tự khai báo record Java của mình (ADR-0008).

## Phương án đã cân nhắc
| Phương án | Ưu | Nhược |
|---|---|---|
| Kafka (chọn) | Replay, nhiều consumer độc lập, ordering theo key, giá trị học tập cao | Nặng hơn khi chạy local, retry/DLQ tự cấu hình, MSK đắt hơn Amazon MQ |
| RabbitMQ | Nhẹ, retry/DLX có sẵn | Không replay (trừ Streams), ít phù hợp roadmap nhiều consumer |
| REST đồng bộ | Đơn giản | Coupling thời gian chạy, `content` phụ thuộc `discovery` sống |
