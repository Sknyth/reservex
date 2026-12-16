ALTER TABLE users ADD COLUMN refresh_token VARCHAR(255);

-- Existing accounts have no token hash until their next sign-in.
UPDATE users SET refresh_token = 'legacy:' || id::text;

ALTER TABLE users
    ALTER COLUMN refresh_token SET NOT NULL,
    ADD CONSTRAINT users_refresh_token_key UNIQUE (refresh_token);
