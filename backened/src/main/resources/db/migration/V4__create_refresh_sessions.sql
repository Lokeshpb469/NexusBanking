CREATE TABLE auth_sessions (

                               id UUID PRIMARY KEY,

                               user_id BIGINT NOT NULL,

                               created_at TIMESTAMPTZ NOT NULL,

                               expires_at TIMESTAMPTZ NOT NULL,

                               revoked_at TIMESTAMPTZ,

                               CONSTRAINT fk_auth_sessions_user
                                   FOREIGN KEY (user_id)
                                       REFERENCES users(id),

                               CONSTRAINT chk_session_expiration
                                   CHECK (expires_at > created_at)
);

CREATE INDEX idx_auth_sessions_user_id
    ON auth_sessions(user_id);


CREATE TABLE refresh_tokens (

                                id UUID PRIMARY KEY,

                                session_id UUID NOT NULL,

                                token_hash VARCHAR(64) NOT NULL UNIQUE,

                                created_at TIMESTAMPTZ NOT NULL,

                                consumed_at TIMESTAMPTZ,

                                CONSTRAINT fk_refresh_tokens_session
                                    FOREIGN KEY (session_id)
                                        REFERENCES auth_sessions(id),

                                CONSTRAINT chk_refresh_token_hash
                                    CHECK (
                                        token_hash ~ '^[0-9a-f]{64}$'
),

    CONSTRAINT chk_consumed_timestamp
        CHECK (
            consumed_at IS NULL
            OR consumed_at >= created_at
        )
);

CREATE INDEX idx_refresh_tokens_session_id
    ON refresh_tokens(session_id);

CREATE UNIQUE INDEX uq_session_unconsumed_token
    ON refresh_tokens(session_id)
    WHERE consumed_at IS NULL;