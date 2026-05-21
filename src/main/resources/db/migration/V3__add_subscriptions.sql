-- =========================
-- Subscriptions
-- =========================
CREATE TABLE IF NOT EXISTS subscriptions
(
    id                         UUID        PRIMARY KEY,
    user_id                    UUID        NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    account_id                 UUID        NOT NULL,
    category_id                UUID        NOT NULL,
    name                       TEXT        NOT NULL,
    amount                     BIGINT      NOT NULL CHECK (amount > 0),
    currency                   VARCHAR(3)  NOT NULL DEFAULT 'COP',
    frequency                  VARCHAR(20) NOT NULL CHECK (frequency IN ('DAILY', 'WEEKLY', 'BIWEEKLY', 'MONTHLY', 'YEARLY')),
    next_due_date              DATE        NOT NULL,
    last_paid_date             DATE,
    reminder_days_before       INTEGER     NOT NULL DEFAULT 3 CHECK (reminder_days_before >= 0),
    last_reminder_for_due_date DATE,
    auto_renew                 BOOLEAN     NOT NULL DEFAULT TRUE,
    status                     VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' CHECK (status IN ('ACTIVE', 'PAUSED', 'CANCELED')),
    created_at                 TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at                 TIMESTAMPTZ NOT NULL DEFAULT now(),
    deleted_at                 TIMESTAMPTZ,

    FOREIGN KEY (user_id, account_id) REFERENCES accounts (user_id, id) ON DELETE CASCADE,
    FOREIGN KEY (user_id, category_id) REFERENCES categories (user_id, id)
);

CREATE INDEX IF NOT EXISTS idx_subscriptions_user
    ON subscriptions (user_id)
    WHERE deleted_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_subscriptions_reminders
    ON subscriptions (next_due_date)
    WHERE status = 'ACTIVE' AND deleted_at IS NULL;

-- =========================
-- Subscription payments
-- =========================
CREATE TABLE IF NOT EXISTS subscription_payments
(
    id              UUID        PRIMARY KEY,
    subscription_id UUID        NOT NULL REFERENCES subscriptions (id) ON DELETE CASCADE,
    transaction_id  UUID                 REFERENCES transactions (id) ON DELETE SET NULL,
    due_date        DATE        NOT NULL,
    paid_date       DATE        NOT NULL,
    amount          BIGINT      NOT NULL CHECK (amount > 0),
    currency        VARCHAR(3)  NOT NULL DEFAULT 'COP',
    created_at      TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_subscription_payments_subscription_paid
    ON subscription_payments (subscription_id, paid_date DESC, created_at DESC);
