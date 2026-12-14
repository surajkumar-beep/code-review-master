CREATE TABLE analysis_findings (
    id BIGSERIAL PRIMARY KEY,
    review_request_id BIGINT NOT NULL REFERENCES review_requests (id) ON DELETE CASCADE,
    file_path VARCHAR(500),
    line_number INTEGER,
    category VARCHAR(20) NOT NULL,
    severity VARCHAR(20) NOT NULL,
    message VARCHAR(2000) NOT NULL,
    source VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE INDEX idx_analysis_request ON analysis_findings (review_request_id);