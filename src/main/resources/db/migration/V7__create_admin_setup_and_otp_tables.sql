
-- Tracks whether the restaurant's initial administrator setup
-- has already been completed.
CREATE TABLE identity.setup_state (
    id SMALLINT PRIMARY KEY CHECK (id = 1),
    completed BOOLEAN NOT NULL DEFAULT FALSE,
    completed_at TIMESTAMPTZ,
    admin_user_id UUID,

    CONSTRAINT fk_setup_admin
        FOREIGN KEY (admin_user_id)
        REFERENCES identity.users(id),

    CONSTRAINT chk_setup_completion
        CHECK (
            (completed = FALSE AND completed_at IS NULL AND admin_user_id IS NULL)
            OR
            (completed = TRUE AND completed_at IS NOT NULL AND admin_user_id IS NOT NULL)
        )
);

-- Exactly one setup-state record for this restaurant.
INSERT INTO identity.setup_state (id, completed)
VALUES (1, FALSE);


-- Stores temporary OTP verification challenges.
CREATE TABLE identity.otp_challenges (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL,
    purpose VARCHAR(50) NOT NULL,
    code_hash VARCHAR(255) NOT NULL,
    verification_token_hash VARCHAR(255),
    expires_at TIMESTAMPTZ NOT NULL,
    verified_at TIMESTAMPTZ,
    consumed_at TIMESTAMPTZ,
    attempts INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT chk_otp_attempts
        CHECK (attempts >= 0)
);

CREATE INDEX idx_otp_challenges_email_purpose
ON identity.otp_challenges (email, purpose);

CREATE INDEX idx_otp_challenges_expiration
ON identity.otp_challenges (expires_at);
