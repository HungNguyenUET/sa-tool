-- media_db: asset metadata. Binaries live in MinIO (S3 API).
CREATE TABLE asset (
    id            UUID PRIMARY KEY,
    workspace_id  UUID         NOT NULL,
    uploaded_by   UUID         NOT NULL,
    storage_key   VARCHAR(500) NOT NULL UNIQUE,
    mime_type     VARCHAR(100) NOT NULL,
    size_bytes    BIGINT       NOT NULL,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE asset_alt_text (
    asset_id  UUID         NOT NULL REFERENCES asset (id) ON DELETE CASCADE,
    locale    VARCHAR(10)  NOT NULL,
    alt_text  VARCHAR(500) NOT NULL,
    PRIMARY KEY (asset_id, locale)
);
