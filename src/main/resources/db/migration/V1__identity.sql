CREATE SEQUENCE user_id_seq
 START WITH 1
 INCREMENT BY 1;

CREATE TABLE users(
    id BIGINT PRIMARY KEY DEFAULT NEXTVAL('user_id_seq'),
    email VARCHAR(255) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL  DEFAULT NOW()
    );

ALTER SEQUENCE user_id_seq OWNED BY users.id;

CREATE SEQUENCE refresh_tokens_id_seq
 START WITH 1
 INCREMENT BY 1;

CREATE TABLE refresh_tokens(
    id BIGINT PRIMARY KEY DEFAULT NEXTVAL('refresh_tokens_id_seq'),
    user_id BIGINT NOT NULL,
    token_hash char(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL ,
    revoked_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL DEFAULT  NOW(),

    CONSTRAINT fk_refresh_tokens_user
                          FOREIGN KEY (user_id)
                          REFERENCES users(id)
                          ON DELETE CASCADE
);

ALTER SEQUENCE refresh_tokens_id_seq
  OWNED BY refresh_tokens.id;


CREATE INDEX idx_refresh_token_user_id
 ON refresh_tokens(user_id);
