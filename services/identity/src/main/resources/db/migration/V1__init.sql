-- identity_db: author accounts. MVP has one default workspace and one author.
CREATE TABLE author (
    id             UUID PRIMARY KEY,
    workspace_id   UUID         NOT NULL,
    email          VARCHAR(320) NOT NULL,
    display_name   VARCHAR(120) NOT NULL,
    password_hash  VARCHAR(100) NOT NULL,
    created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_author_workspace_email UNIQUE (workspace_id, email)
);
