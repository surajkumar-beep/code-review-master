CREATE TABLE user_profiles (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE REFERENCES users (id) ON DELETE CASCADE,
    bio VARCHAR(500),
    experience_years INTEGER NOT NULL DEFAULT 0,
    profile_picture_path VARCHAR(255),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL
);

CREATE TABLE user_skills (
    profile_id BIGINT NOT NULL REFERENCES user_profiles (id) ON DELETE CASCADE,
    skill VARCHAR(50) NOT NULL,
    PRIMARY KEY (profile_id, skill)
);