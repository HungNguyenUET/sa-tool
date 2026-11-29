-- content_db: posts and their translations (ADR-003, ADR-005), plus the transactional outbox (ADR-006).

CREATE TABLE series (
    id            UUID PRIMARY KEY,
    workspace_id  UUID        NOT NULL,
    created_at    TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE TABLE series_translation (
    series_id    UUID         NOT NULL REFERENCES series (id) ON DELETE CASCADE,
    locale       VARCHAR(10)  NOT NULL,
    slug         VARCHAR(200) NOT NULL,
    title        VARCHAR(300) NOT NULL,
    description  TEXT,
    PRIMARY KEY (series_id, locale)
);
CREATE UNIQUE INDEX uq_series_translation_slug ON series_translation (locale, slug);

CREATE TABLE post (
    id              UUID PRIMARY KEY,
    workspace_id    UUID        NOT NULL,
    author_id       UUID        NOT NULL,          -- id from identity-service, no FK across services
    default_locale  VARCHAR(10) NOT NULL DEFAULT 'vi',
    series_id       UUID REFERENCES series (id) ON DELETE SET NULL,
    series_order    INTEGER,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT now(),
    version         BIGINT      NOT NULL DEFAULT 0
);

CREATE TABLE post_translation (
    post_id       UUID         NOT NULL REFERENCES post (id) ON DELETE CASCADE,
    locale        VARCHAR(10)  NOT NULL,
    slug          VARCHAR(200) NOT NULL,
    title         VARCHAR(300) NOT NULL,
    summary       VARCHAR(1000),
    body_md       TEXT         NOT NULL DEFAULT '',
    status        VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'PUBLISHED')),
    published_at  TIMESTAMPTZ,
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    PRIMARY KEY (post_id, locale)
);
CREATE UNIQUE INDEX uq_post_translation_slug ON post_translation (locale, slug);

CREATE TABLE post_revision (
    id          BIGSERIAL PRIMARY KEY,
    post_id     UUID        NOT NULL,
    locale      VARCHAR(10) NOT NULL,
    version     INTEGER     NOT NULL,
    body_md     TEXT        NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT now(),
    FOREIGN KEY (post_id, locale) REFERENCES post_translation (post_id, locale) ON DELETE CASCADE,
    CONSTRAINT uq_post_revision UNIQUE (post_id, locale, version)
);

CREATE TABLE tag (
    id            UUID PRIMARY KEY,
    workspace_id  UUID        NOT NULL,
    key           VARCHAR(100) NOT NULL,
    CONSTRAINT uq_tag_key UNIQUE (workspace_id, key)
);

CREATE TABLE tag_translation (
    tag_id  UUID         NOT NULL REFERENCES tag (id) ON DELETE CASCADE,
    locale  VARCHAR(10)  NOT NULL,
    name    VARCHAR(100) NOT NULL,
    slug    VARCHAR(100) NOT NULL,
    PRIMARY KEY (tag_id, locale)
);

CREATE TABLE post_tag (
    post_id  UUID NOT NULL REFERENCES post (id) ON DELETE CASCADE,
    tag_id   UUID NOT NULL REFERENCES tag (id) ON DELETE CASCADE,
    PRIMARY KEY (post_id, tag_id)
);

-- Transactional outbox: written in the same transaction as the state change,
-- relayed to Kafka by a background publisher. Rows are kept for replay.
CREATE TABLE outbox_event (
    id              UUID PRIMARY KEY,               -- = eventId, consumers dedupe on it
    aggregate_type  VARCHAR(50)  NOT NULL,
    aggregate_id    UUID         NOT NULL,          -- = Kafka partition key
    event_type      VARCHAR(100) NOT NULL,
    payload         JSONB        NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT now(),
    published_at    TIMESTAMPTZ
);
CREATE INDEX ix_outbox_unpublished ON outbox_event (created_at) WHERE published_at IS NULL;
