# ADR-0005: Nội dung đa ngôn ngữ bằng bảng translation

- Trạng thái: Accepted
- Ngày: 2026-11-29

## Quyết định
Mỗi entity có nội dung hiển thị có bảng translation riêng: `post_translation`, `tag_translation`, `series_translation`, `asset_alt_text`.
Khoá chính `(entity_id, locale)`, slug unique theo `(locale, slug)`. Publish theo từng bản dịch.
Locale đầu tiên và mặc định: `vi`. URL public dạng `/{locale}/posts/{slug}`.

## Phương án đã cân nhắc
| Phương án | Ưu | Nhược |
|---|---|---|
| Bảng translation (chọn) | Index, FTS, status, revision theo từng locale; thêm ngôn ngữ không cần migration | Nhiều bảng hơn, query cần join theo locale |
| JSONB `{vi: ..., en: ...}` | Ít bảng | Khó index slug, khó publish riêng từng locale |
| Mỗi ngôn ngữ một bài độc lập | Đơn giản | Mất liên kết giữa các bản dịch |

## Hệ quả
Event mang `locale`: `PostTranslationPublished`, `PostTranslationUnpublished`. Read model của `discovery` có khoá `(post_id, locale)`.
