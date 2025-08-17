CREATE TABLE IF NOT EXISTS limit_account (
    client_id              BIGINT          PRIMARY KEY,
    daily_limit            DECIMAL(19,2)   NOT NULL CHECK (daily_limit >= 0),
    remaining_limit        DECIMAL(19,2)   NOT NULL CHECK (remaining_limit >= 0),
    last_reset_limit_date  TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS limit_operation (
    operation_id            UUID            PRIMARY KEY,
    client_id               BIGINT          NOT NULL REFERENCES limit_account(client_id),
    amount                  DECIMAL(19,2)   NOT NULL CHECK (amount >= 0),
    type                    VARCHAR(16)     NOT NULL,
    related_operation_id    UUID,
    created_at              TIMESTAMPTZ     NOT NULL DEFAULT CURRENT_TIMESTAMP
    );