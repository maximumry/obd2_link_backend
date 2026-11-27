BEGIN;

ALTER TABLE users ADD COLUMN user_handle bytea;

-- 既存アカウントでは、従来の追加登録で端末へ渡した4バイトの値を引き継ぐ。
UPDATE users SET user_handle = int4send(id);

ALTER TABLE users
    ALTER COLUMN user_handle SET DEFAULT uuid_send(gen_random_uuid()),
    ALTER COLUMN user_handle SET NOT NULL,
    ADD CONSTRAINT users_user_handle_unique UNIQUE (user_handle);

COMMIT;
