# ADR-0004: Search bằng PostgreSQL full-text search

- Trạng thái: Proposed
- Ngày: 2026-11-29

## Quyết định
`discovery` giữ read model `post_view` với cột `search_vector` (GIN index).
Text search config theo locale: `simple` + `unaccent` cho `vi`, `english` cho `en`.

## Phương án đã cân nhắc
| Phương án | Ưu | Nhược |
|---|---|---|
| PostgreSQL FTS (chọn) | Không thêm container, đủ cho vài nghìn bài | Ranking tiếng Việt thô (không có stemmer) |
| Elasticsearch / OpenSearch | Ranking, analyzer tiếng Việt tốt | Nặng, thêm một hệ thống phải vận hành |

## Hệ quả
Đánh giá lại khi số bài hoặc yêu cầu chất lượng search tăng. Vì search nằm sau `discovery`, đổi engine không ảnh hưởng service khác.
