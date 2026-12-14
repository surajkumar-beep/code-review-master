CREATE TABLE review_history (
    id BIGSERIAL PRIMARY KEY,
    review_request_id BIGINT NOT NULL REFERENCES review_requests (id) ON DELETE CASCADE,
    actor_id BIGINT REFERENCES users (id) ON DELETE SET NULL,
    event_type VARCHAR(40) NOT NULL,
    summary VARCHAR(500) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_review_history_request ON review_history (review_request_id, id);