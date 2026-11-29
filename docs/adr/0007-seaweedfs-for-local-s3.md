# ADR-0007: SeaweedFS làm S3 local

- Trạng thái: Proposed
- Ngày: 2026-11-29

## Bối cảnh
`media` lưu file qua S3 API: local dùng một S3-compatible server, AWS dùng S3 thật.
Thiết kế ban đầu dùng MinIO, nhưng khi dựng môi trường, image `minio/minio` trên Docker Hub không còn pull được.

## Quyết định
Dùng SeaweedFS (`chrislusf/seaweedfs`, Apache-2.0) chạy `server -s3`, port 8333.
Code chỉ dùng AWS SDK S3 chuẩn với `endpoint` cấu hình được, nên đổi sang MinIO, Garage hay AWS S3 chỉ là đổi config.

## Phương án đã cân nhắc
| Phương án | Ưu | Nhược |
|---|---|---|
| SeaweedFS (chọn) | Image công khai, nhẹ, S3 API đủ dùng | Ít phổ biến hơn MinIO |
| MinIO | Phổ biến nhất | Image Docker Hub không pull được tại thời điểm dựng |
| LocalStack | Giả lập nhiều dịch vụ AWS | Nặng, vượt nhu cầu |
