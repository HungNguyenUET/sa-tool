-- discovery_db: denormalized read model built from content events (ADR-004).
CREATE EXTENSION IF NOT EXISTS unaccent;

CREATE TABLE post_view (
    post_id        UUID         NOT NULL,
    locale         VARCHAR(10)  NOT NULL,
    workspace_id   UUID         NOT NULL,
    slug           VARCHAR(200) NOT NULL,
    title          VARCHAR(300) NOT NULL,
    summary        VARCHAR(1000),
    body_md        TEXT         NOT NULL,
    tags           TEXT[]       NOT NULL DEFAULT '{}',
    series_id      UUID,
    series_order   INTEGER,
    published_at   TIMESTAMPTZ  NOT NULL,
    search_vector  TSVECTOR,
    PRIMARY KEY (post_id, locale)
);
CREATE UNIQUE INDEX uq_post_view_slug ON post_view (locale, slug);
CREATE INDEX ix_post_view_search ON post_view USING GIN (search_vector);
CREATE INDEX ix_post_view_tags ON post_view USING GIN (tags);

-- Idempotent consumer: an eventId is applied at most once.
CREATE TABLE processed_event (
    event_id      UUID PRIMARY KEY,
    processed_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);
