CREATE SEQUENCE accounts_id_seq
  START WITH 1
  INCREMENT BY 1;

CREATE TABLE accounts(
    id BIGINT PRIMARY KEY DEFAULT NEXTVAL('accounts_id_seq'),
    user_id BIGINT NOT NULL UNIQUE,
    currency CHAR(3) NOT NULL,
    balance NUMERIC(19,2) NOT NULL DEFAULT 0,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMP NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_accounts_balance_non_negetive
                     CHECK ( balance >= 0 ),

    CONSTRAINT fk_accounts_user
                     FOREIGN KEY (user_id)
                     REFERENCES users(id)
);

ALTER SEQUENCE accounts_id_seq OWNED BY accounts.id;