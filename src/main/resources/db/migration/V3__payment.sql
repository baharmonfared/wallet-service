CREATE SEQUENCE transactions_id_seq
  START WITH 1
  INCREMENT BY 1;

CREATE TABLE transactions
(
    id                   BIGINT PRIMARY KEY      DEFAULT NEXTVAL('transactions_id_seq'),
    type                 VARCHAR(20)    NOT NULL,
    from_account_id      BIGINT,
    to_account_id        BIGINT         NOT NULL,
    initiator_account_id BIGINT         NOT NULL,
    amount               NUMERIC(19, 2) NOT NULL,
    currency             char(3)        NOT NULL,
    idempotency_key      VARCHAR(64)    NOT NULL,
    request_hash         CHAR(64)       NOT NULL,
    created_at           TIMESTAMP      NOT NULL DEFAULT NOW(),

    CONSTRAINT chk_transactions_type
        check ( type IN ('TOPUP', 'TRANSFER')),
    CONSTRAINT chk_transactions_amount
        check ( amount > 0 ),
    CONSTRAINT chk_transactions_accounts
        check (
            (type = 'TOPUP' AND from_account_id is null)
                or
            (type = 'TRANSFER' AND from_account_id is not null
                AND from_account_id <> to_account_id)
            ),

    CONSTRAINT uq_transactions_idempotency
        UNIQUE (initiator_account_id, idempotency_key),
    CONSTRAINT fk_transactions_from_accounts
        FOREIGN KEY (from_account_id)
            REFERENCES accounts (id),
    CONSTRAINT fk_transactions_initiator_accounts
        FOREIGN KEY (initiator_account_id)
            REFERENCES accounts (id)

);

ALTER SEQUENCE transactions_id_seq OWNED BY transactions.id;

CREATE INDEX idx_transactions_from_accounts_created_at
ON  transactions(from_account_id, created_at DESC );

CREATE INDEX idx_transactions_to_accounts_created_at
ON  transactions(to_account_id, created_at DESC );


