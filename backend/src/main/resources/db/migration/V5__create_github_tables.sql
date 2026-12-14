CREATE TABLE github_accounts (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    github_login VARCHAR(100) NOT NULL,
    github_user_id BIGINT NOT NULL,
    access_token VARCHAR(255) NOT NULL,
    connected_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE repositories (
    id BIGSERIAL PRIMARY KEY,
    project_id BIGINT NOT NULL REFERENCES projects (id) ON DELETE CASCADE,
    github_repo_id BIGINT NOT NULL,
    full_name VARCHAR(200) NOT NULL,
    name VARCHAR(100) NOT NULL,
    default_branch VARCHAR(100),
    html_url VARCHAR(255) NOT NULL,
    is_private BOOLEAN NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_project_repo UNIQUE (project_id, github_repo_id)
);