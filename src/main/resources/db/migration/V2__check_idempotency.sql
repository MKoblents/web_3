CREATE TABLE check_idempotency (
    user_id BIGINT NOT NULL REFERENCES users(id),
    idempotency_key VARCHAR(255) NOT NULL,
    request_hash VARCHAR(64) NOT NULL,
    response_body TEXT,
    PRIMARY KEY (user_id, idempotency_key)
);
