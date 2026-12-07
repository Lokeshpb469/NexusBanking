ALTER TABLE users
    ADD CONSTRAINT chk_users_normalized_email
        CHECK (
            email = LOWER(BTRIM(email))
            );