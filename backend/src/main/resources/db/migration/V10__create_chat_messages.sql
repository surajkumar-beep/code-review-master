CREATE TABLE chat_messages (
    id BIGSERIAL PRIMARY KEY,
    review_request_id BIGINT NOT NULL REFERENCES review_requests (id) ON DELETE CASCADE,
    author_id BIGINT NOT NULL REFERENCES users (id),
    body VARCHAR(1000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_chat_messages_request ON chat_messages (review_request_id, id);