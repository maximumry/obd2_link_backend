BEGIN;

CREATE TABLE reauth_tokens (
    id bigint GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id integer NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    session_id bigint NOT NULL REFERENCES sessions(session_id) ON DELETE CASCADE,
    token_hash varchar(64) NOT NULL UNIQUE,
    purpose varchar(32) NOT NULL,
    target_id text,
    expires_at timestamptz NOT NULL
);

CREATE INDEX idx_reauth_tokens_user_id ON reauth_tokens (user_id);
CREATE INDEX idx_reauth_tokens_session_id ON reauth_tokens (session_id);
CREATE INDEX idx_reauth_tokens_expires_at ON reauth_tokens (expires_at);

COMMIT;
