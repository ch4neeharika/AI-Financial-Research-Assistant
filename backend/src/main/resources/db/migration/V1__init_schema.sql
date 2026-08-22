CREATE TABLE users (
    id              UUID PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    full_name       VARCHAR(255) NOT NULL,
    role            VARCHAR(50)  NOT NULL,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE documents (
    id                 UUID PRIMARY KEY,
    user_id            UUID         NOT NULL REFERENCES users (id),
    original_filename  VARCHAR(512) NOT NULL,
    storage_path       VARCHAR(1024) NOT NULL,
    content_type       VARCHAR(127) NOT NULL,
    file_size_bytes    BIGINT       NOT NULL,
    page_count         INTEGER,
    status             VARCHAR(50)  NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_documents_user_id ON documents (user_id);

CREATE TABLE document_pages (
    id              UUID PRIMARY KEY,
    document_id     UUID    NOT NULL REFERENCES documents (id) ON DELETE CASCADE,
    page_number     INTEGER NOT NULL,
    extracted_text  TEXT,
    UNIQUE (document_id, page_number)
);

CREATE INDEX idx_document_pages_document_id ON document_pages (document_id);

CREATE TABLE conversations (
    id          UUID PRIMARY KEY,
    user_id     UUID         NOT NULL REFERENCES users (id),
    title       VARCHAR(255),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_conversations_user_id ON conversations (user_id);

CREATE TABLE queries (
    id               UUID PRIMARY KEY,
    conversation_id  UUID NOT NULL REFERENCES conversations (id) ON DELETE CASCADE,
    document_id      UUID REFERENCES documents (id),
    question         TEXT NOT NULL,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_queries_conversation_id ON queries (conversation_id);

CREATE TABLE answers (
    id          UUID PRIMARY KEY,
    query_id    UUID         NOT NULL UNIQUE REFERENCES queries (id) ON DELETE CASCADE,
    content     TEXT         NOT NULL,
    model_name  VARCHAR(128),
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE citations (
    id                UUID PRIMARY KEY,
    answer_id         UUID NOT NULL REFERENCES answers (id) ON DELETE CASCADE,
    document_page_id  UUID NOT NULL REFERENCES document_pages (id),
    snippet           TEXT,
    relevance_score   NUMERIC(5, 4)
);

CREATE INDEX idx_citations_answer_id ON citations (answer_id);
