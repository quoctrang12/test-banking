CREATE TABLE account (
    id                BIGSERIAL PRIMARY KEY,
    account_number    VARCHAR(20)  NOT NULL,
    customer_id       BIGINT       NOT NULL,
    owner_user_id     BIGINT,
    balance           NUMERIC(19, 2) NOT NULL DEFAULT 0,
    transaction_limit NUMERIC(19, 2) NOT NULL,
    status            VARCHAR(20)  NOT NULL,
    opened_date       TIMESTAMP,
    active            BOOLEAN      NOT NULL DEFAULT TRUE,
    version           BIGINT,
    created_by        VARCHAR(100),
    updated_by        VARCHAR(100),
    created_datetime     TIMESTAMP,
    updated_datetime     TIMESTAMP
);
CREATE UNIQUE INDEX ux_account_number ON account (account_number);
CREATE INDEX ix_account_customer ON account (customer_id);
CREATE INDEX ix_account_owner_user ON account (owner_user_id);

CREATE TABLE transaction (
    id                      BIGSERIAL PRIMARY KEY,
    account_id              BIGINT       NOT NULL REFERENCES account (id),
    counterparty_account_id BIGINT,
    type                    VARCHAR(20)  NOT NULL,
    direction               VARCHAR(10)  NOT NULL,
    amount                  NUMERIC(19, 2) NOT NULL,
    fee                     NUMERIC(19, 2) NOT NULL DEFAULT 0,
    balance_after           NUMERIC(19, 2),
    location                VARCHAR(255),
    transaction_time        TIMESTAMP    NOT NULL,
    description             VARCHAR(500),
    active                  BOOLEAN      NOT NULL DEFAULT TRUE,
    version                 BIGINT,
    created_by              VARCHAR(100),
    updated_by              VARCHAR(100),
    created_datetime           TIMESTAMP,
    updated_datetime           TIMESTAMP
);
CREATE INDEX ix_transaction_account_time ON transaction (account_id, transaction_time);

CREATE TABLE account_status_history (
    id           BIGSERIAL PRIMARY KEY,
    account_id   BIGINT      NOT NULL,
    old_status   VARCHAR(20),
    new_status   VARCHAR(20) NOT NULL,
    reason       VARCHAR(500),
    changed_by   VARCHAR(100),
    changed_at   TIMESTAMP   NOT NULL,
    active       BOOLEAN     NOT NULL DEFAULT TRUE,
    version      BIGINT,
    created_by   VARCHAR(100),
    updated_by   VARCHAR(100),
    created_datetime TIMESTAMP,
    updated_datetime TIMESTAMP
);
CREATE INDEX ix_status_history_account ON account_status_history (account_id);
