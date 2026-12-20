CREATE TABLE pending_registrations (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(150) NOT NULL UNIQUE,
    full_name     VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    otp_hash      VARCHAR(64)  NOT NULL,
    expires_at    TIMESTAMPTZ  NOT NULL
);