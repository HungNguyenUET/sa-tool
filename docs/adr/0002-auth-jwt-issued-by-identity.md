# ADR-0002: Identity service cấp JWT, Gateway verify

- Trạng thái: Accepted
- Ngày: 2026-11-29

## Bối cảnh
MVP chỉ có một author. Sau này cần nhiều user, role, và có thể SSO.

## Quyết định
`identity` xác thực author và cấp JWT ký RS256, công bố public key qua JWKS endpoint.
Gateway verify JWT cho các route ghi (admin), chuyển thông tin user xuống service qua header đã verify.
Các route đọc public không cần token.

## Phương án đã cân nhắc
| Phương án | Ưu | Nhược |
|---|---|---|
| JWT tự cấp, chuẩn JWKS (chọn) | Nhẹ, đủ cho 1 user, học được cơ chế | Tự lo rotate key, refresh token |
| Keycloak ngay | Đầy đủ OIDC, SSO | Nặng RAM và vận hành cho 1 user |

## Hệ quả
Vì Gateway chỉ phụ thuộc JWKS, có thể thay `identity` bằng Keycloak khi lên giai đoạn team mà Gateway không đổi.
