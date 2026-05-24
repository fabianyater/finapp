CREATE TABLE IF NOT EXISTS debts
(
    id                    UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id               UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    direction             VARCHAR(20) NOT NULL CHECK (direction IN ('I_OWE', 'OWED_TO_ME')),
    counterparty          TEXT        NOT NULL,
    description           TEXT        NOT NULL,
    note                  TEXT,
    original_amount       BIGINT      NOT NULL CHECK (original_amount > 0),
    outstanding_amount    BIGINT      NOT NULL CHECK (outstanding_amount >= 0),
    currency              VARCHAR(3)  NOT NULL DEFAULT 'COP',
    account_id            UUID                 REFERENCES accounts (id),
    initial_transaction_id UUID                REFERENCES transactions (id),
    due_date              DATE,
    status                VARCHAR(20) NOT NULL DEFAULT 'OPEN' CHECK (status IN ('OPEN', 'PAID', 'CANCELED')),
    created_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at            TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at            TIMESTAMPTZ,

    CONSTRAINT chk_debt_counterparty_not_blank CHECK (length(trim(counterparty)) > 0),
    CONSTRAINT chk_debt_description_not_blank CHECK (length(trim(description)) > 0),
    CONSTRAINT chk_debt_currency CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX IF NOT EXISTS idx_debts_user_status
    ON debts (user_id, status, created_at DESC)
    WHERE deleted_at IS NULL;

CREATE TABLE IF NOT EXISTS debt_payments
(
    id             UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    debt_id        UUID        NOT NULL REFERENCES debts (id) ON DELETE CASCADE,
    account_id     UUID                 REFERENCES accounts (id),
    transaction_id UUID                 REFERENCES transactions (id),
    amount         BIGINT      NOT NULL CHECK (amount > 0),
    currency       VARCHAR(3)  NOT NULL DEFAULT 'COP',
    paid_on        DATE        NOT NULL,
    note           TEXT,
    created_at     TIMESTAMPTZ NOT NULL DEFAULT now(),

    CONSTRAINT chk_debt_payment_currency CHECK (currency ~ '^[A-Z]{3}$')
);

CREATE INDEX IF NOT EXISTS idx_debt_payments_debt
    ON debt_payments (debt_id, paid_on DESC, created_at DESC);
