CREATE TABLE attachments (
    id BIGSERIAL PRIMARY KEY,
    review_request_id BIGINT NOT NULL REFERENCES review_requests (id) ON DELETE CASCADE,
    comment_id BIGINT REFERENCES review_comments (id) ON DELETE CASCADE,
    uploaded_by_id BIGINT NOT NULL REFERENCES users (id),
    original_name VARCHAR(255) NOT NULL,
    stored_name VARCHAR(100) NOT NULL UNIQUE,
    content_type VARCHAR(100) NOT NULL,
    size_bytes BIGINT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_attachments_request ON attachments (review_request_id);