ALTER TABLE check_results
    DROP CONSTRAINT check_results_user_id_fkey,
    ADD CONSTRAINT check_results_user_id_fkey
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;

ALTER TABLE check_idempotency
    DROP CONSTRAINT check_idempotency_user_id_fkey,
    ADD CONSTRAINT check_idempotency_user_id_fkey
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE;
