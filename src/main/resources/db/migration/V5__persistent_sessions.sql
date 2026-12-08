CREATE TABLE persistent_sessions (
    token_hash VARCHAR(64) PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_persistent_sessions_expiry ON persistent_sessions (expires_at);
CREATE INDEX idx_persistent_sessions_user ON persistent_sessions (user_id);
