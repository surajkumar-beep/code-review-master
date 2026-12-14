CREATE TABLE review_comments (
    id BIGSERIAL PRIMARY KEY,
    review_request_id BIGINT NOT NULL REFERENCES review_requests (id) ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES users (id),
    file_path VARCHAR(500) NOT NULL,
    side VARCHAR(10) NOT NULL,
    line_number INTEGER NOT NULL,
    body VARCHAR(2000) NOT NULL,
    parent_id BIGINT REFERENCES review_comments (id) ON DELETE CASCADE,
    resolved BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_review_comments_request ON review_comments (review_request_id);