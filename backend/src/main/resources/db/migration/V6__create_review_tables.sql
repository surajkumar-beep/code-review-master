CREATE TABLE review_requests (
    id BIGSERIAL PRIMARY KEY,
    repository_id BIGINT NOT NULL REFERENCES repositories (id) ON DELETE CASCADE,
    pull_number INTEGER NOT NULL,
    title VARCHAR(255) NOT NULL,
    author_login VARCHAR(100) NOT NULL,
    source_branch VARCHAR(150),
    target_branch VARCHAR(150),
    html_url VARCHAR(255) NOT NULL,
    status VARCHAR(30) NOT NULL,
    created_by_id BIGINT NOT NULL REFERENCES users (id),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_repo_pull UNIQUE (repository_id, pull_number)
);

CREATE TABLE review_assignments (
    id BIGSERIAL PRIMARY KEY,
    review_request_id BIGINT NOT NULL REFERENCES review_requests (id) ON DELETE CASCADE,
    reviewer_id BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    deadline TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_request_reviewer UNIQUE (review_request_id, reviewer_id)
);