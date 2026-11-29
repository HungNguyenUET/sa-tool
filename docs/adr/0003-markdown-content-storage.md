# ADR-0003: Lưu content dạng Markdown thô

- Trạng thái: Proposed
- Ngày: 2026-11-29

## Quyết định
Nội dung bài viết lưu Markdown thô (`body_md`) trong `content_db`, diagram dạng text (Mermaid, sau này C4/Structurizr DSL).
Frontend render bằng `react-markdown` + `mermaid`. Mỗi lần lưu tạo một `post_revision`.

## Phương án đã cân nhắc
| Phương án | Ưu | Nhược |
|---|---|---|
| Markdown thô (chọn) | Portable, diff được, LLM đọc tốt, editor đơn giản | Ít "rich" hơn block editor |
| Block editor JSON (kiểu Notion) | Trải nghiệm soạn thảo tốt | Editor và schema phức tạp hơn nhiều lần |
| File Markdown trong Git | Version control sẵn | Khó làm draft/publish, search, multi-tenant |
