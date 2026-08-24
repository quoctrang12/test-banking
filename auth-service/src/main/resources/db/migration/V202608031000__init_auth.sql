CREATE TABLE user_account (
    id            BIGSERIAL PRIMARY KEY,
    username      VARCHAR(100) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    active        BOOLEAN      NOT NULL DEFAULT TRUE,
    version       BIGINT,
    created_by    VARCHAR(100),
    updated_by    VARCHAR(100),
    created_datetime  TIMESTAMP,
    updated_datetime  TIMESTAMP
);

CREATE UNIQUE INDEX ux_user_account_username ON user_account (username) WHERE active = TRUE;
