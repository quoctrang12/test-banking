CREATE TABLE customer_type (
    id                    BIGSERIAL PRIMARY KEY,
    code                  VARCHAR(50)  NOT NULL,
    name                  VARCHAR(100) NOT NULL,
    max_transaction_limit NUMERIC(19, 2) NOT NULL,
    active                BOOLEAN      NOT NULL DEFAULT TRUE,
    version               BIGINT,
    created_by            VARCHAR(100),
    updated_by            VARCHAR(100),
    created_datetime         TIMESTAMP,
    updated_datetime         TIMESTAMP
);

CREATE TABLE customer (
    id               BIGSERIAL PRIMARY KEY,
    full_name        VARCHAR(200) NOT NULL,
    email            VARCHAR(200) NOT NULL,
    phone            VARCHAR(30),
    location         VARCHAR(255),
    customer_type_id BIGINT REFERENCES customer_type (id),
    user_id          BIGINT,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    version          BIGINT,
    created_by       VARCHAR(100),
    updated_by       VARCHAR(100),
    created_datetime    TIMESTAMP,
    updated_datetime    TIMESTAMP
);

CREATE INDEX ix_customer_type ON customer (customer_type_id);
CREATE INDEX ix_customer_location ON customer (location);
CREATE INDEX ix_customer_user_id ON customer (user_id);
CREATE UNIQUE INDEX ux_customer_email ON customer (email) WHERE active = TRUE;

INSERT INTO customer_type (code, name, max_transaction_limit, active, version) VALUES
    ('INDIVIDUAL', 'Ca nhan',      100000000,   TRUE, 0),
    ('ENTERPRISE', 'Doanh nghiep', 5000000000,  TRUE, 0),
    ('VIP',        'VIP',          20000000000, TRUE, 0);
