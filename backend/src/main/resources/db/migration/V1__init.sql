CREATE TABLE transactions (
    id           BIGSERIAL PRIMARY KEY,
    bank         VARCHAR(20)    NOT NULL,
    account_last4 VARCHAR(4),
    type         VARCHAR(10)    NOT NULL,
    amount       NUMERIC(14,2)  NOT NULL,
    merchant     VARCHAR(200),
    category     VARCHAR(50)    NOT NULL,
    occurred_at  TIMESTAMP      NOT NULL,
    balance      NUMERIC(14,2),
    reference    VARCHAR(64),
    source       VARCHAR(20)    NOT NULL,
    dedupe_key   VARCHAR(64)    NOT NULL UNIQUE,
    created_at   TIMESTAMP      NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX idx_tx_occurred ON transactions (occurred_at);
