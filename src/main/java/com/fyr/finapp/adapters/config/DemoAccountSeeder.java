package com.fyr.finapp.adapters.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

@Component
public class DemoAccountSeeder implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(DemoAccountSeeder.class);

    private static final UUID USER_ID = UUID.fromString("00000000-0000-4000-8000-000000000001");
    private static final UUID CASH_ACCOUNT_ID = UUID.fromString("00000000-0000-4000-8000-000000000101");
    private static final UUID BANK_ACCOUNT_ID = UUID.fromString("00000000-0000-4000-8000-000000000102");
    private static final UUID SALARY_CATEGORY_ID = UUID.fromString("00000000-0000-4000-8000-000000000201");
    private static final UUID FOOD_CATEGORY_ID = UUID.fromString("00000000-0000-4000-8000-000000000202");
    private static final UUID TRANSPORT_CATEGORY_ID = UUID.fromString("00000000-0000-4000-8000-000000000203");
    private static final UUID SUBSCRIPTION_CATEGORY_ID = UUID.fromString("00000000-0000-4000-8000-000000000204");
    private static final UUID BUDGET_ID = UUID.fromString("00000000-0000-4000-8000-000000000301");
    private static final UUID RECURRING_ID = UUID.fromString("00000000-0000-4000-8000-000000000401");
    private static final UUID SUBSCRIPTION_ID = UUID.fromString("00000000-0000-4000-8000-000000000501");
    private static final UUID DEBT_ID = UUID.fromString("00000000-0000-4000-8000-000000000601");

    private final DemoAccountProperties properties;
    private final JdbcTemplate jdbcTemplate;
    private final PasswordEncoder passwordEncoder;
    private UUID demoUserId = USER_ID;

    public DemoAccountSeeder(
            DemoAccountProperties properties,
            JdbcTemplate jdbcTemplate,
            PasswordEncoder passwordEncoder) {
        this.properties = properties;
        this.jdbcTemplate = jdbcTemplate;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seed(false);
    }

    @Transactional
    public void reset() {
        seed(true);
    }

    public boolean canSeed() {
        return properties.getPassword() != null && !properties.getPassword().isBlank();
    }

    private void seed(boolean resetData) {
        boolean hasDemoPassword = properties.getPassword() != null && !properties.getPassword().isBlank();
        if (!properties.isSeedEnabled() && !hasDemoPassword) {
            return;
        }
        if (!hasDemoPassword) {
            throw new IllegalStateException("DEMO_ACCOUNT_PASSWORD is required when DEMO_ACCOUNT_SEED_ENABLED=true");
        }

        seedUser();
        if (resetData) {
            deleteDemoData();
        }
        seedPreferences();
        seedAccounts();
        seedCategories();
        seedTransactions();
        seedBudget();
        seedRecurringTransaction();
        seedSubscription();
        seedDebt();
        seedNotification();

        log.info("Demo account {} for email={}", resetData ? "reset" : "seeded", properties.getEmail());
    }

    private void deleteDemoData() {
        jdbcTemplate.update("DELETE FROM notifications WHERE user_id = ?", demoUserId);
        jdbcTemplate.update("DELETE FROM account_invitations WHERE inviter_id = ? OR invitee_id = ?", demoUserId, demoUserId);
        jdbcTemplate.update("""
                DELETE FROM subscription_payments
                WHERE subscription_id IN (SELECT id FROM subscriptions WHERE user_id = ?)
                """, demoUserId);
        jdbcTemplate.update("DELETE FROM subscriptions WHERE user_id = ?", demoUserId);
        jdbcTemplate.update("""
                DELETE FROM debt_payments
                WHERE debt_id IN (SELECT id FROM debts WHERE user_id = ?)
                """, demoUserId);
        jdbcTemplate.update("DELETE FROM debts WHERE user_id = ?", demoUserId);
        jdbcTemplate.update("DELETE FROM budgets WHERE user_id = ?", demoUserId);
        jdbcTemplate.update("DELETE FROM recurring_transactions WHERE user_id = ?", demoUserId);
        jdbcTemplate.update("""
                DELETE FROM transaction_tags
                WHERE transaction_id IN (SELECT id FROM transactions WHERE user_id = ?)
                """, demoUserId);
        jdbcTemplate.update("DELETE FROM transactions WHERE user_id = ?", demoUserId);
        jdbcTemplate.update("DELETE FROM account_members WHERE user_id = ? OR account_id IN (SELECT id FROM accounts WHERE user_id = ?)", demoUserId, demoUserId);
        jdbcTemplate.update("DELETE FROM accounts WHERE user_id = ?", demoUserId);
        jdbcTemplate.update("DELETE FROM categories WHERE user_id = ?", demoUserId);
        jdbcTemplate.update("""
                UPDATE user_preferences
                SET locale = 'es-CO',
                    currency = 'COP',
                    timezone = 'America/Bogota',
                    theme = 'system',
                    first_day_of_week = 1,
                    date_format = 'yyyy-MM-dd',
                    updated_at = now()
                WHERE user_id = ?
                """, demoUserId);
    }

    private void seedUser() {
        jdbcTemplate.update("""
                INSERT INTO users (id, name, surname, username, email, password_hash, email_verified, created_at, updated_at)
                VALUES (?, 'Demo', 'FinApp', 'demo', ?, ?, true, now(), now())
                ON CONFLICT (email) DO UPDATE
                SET password_hash = EXCLUDED.password_hash,
                    email_verified = true,
                    updated_at = now()
                """, USER_ID, properties.getEmail(), passwordEncoder.encode(properties.getPassword()));
        demoUserId = jdbcTemplate.queryForObject(
                "SELECT id FROM users WHERE email = ?",
                UUID.class,
                properties.getEmail()
        );
    }

    private void seedPreferences() {
        jdbcTemplate.update("""
                INSERT INTO user_preferences (user_id, locale, currency, timezone, theme, first_day_of_week, date_format)
                VALUES (?, 'es-CO', 'COP', 'America/Bogota', 'system', 1, 'yyyy-MM-dd')
                ON CONFLICT (user_id) DO NOTHING
                """, demoUserId);
    }

    private void seedAccounts() {
        jdbcTemplate.update("UPDATE accounts SET is_default = false WHERE user_id = ?", demoUserId);
        upsertAccount(CASH_ACCOUNT_ID, "Bolsillo diario", "CASH", 320_000, "cash", "#10b981", true);
        upsertAccount(BANK_ACCOUNT_ID, "Cuenta bancaria", "BANK", 2_450_000, "bank", "#3b82f6", false);
        jdbcTemplate.update("""
                INSERT INTO account_members (account_id, user_id, invited_by, joined_at)
                VALUES (?, ?, NULL, now()), (?, ?, NULL, now())
                ON CONFLICT DO NOTHING
                """, CASH_ACCOUNT_ID, demoUserId, BANK_ACCOUNT_ID, demoUserId);
    }

    private void upsertAccount(UUID id, String name, String type, long balance, String icon, String color, boolean isDefault) {
        jdbcTemplate.update("""
                INSERT INTO accounts (id, user_id, name, type, initial_balance, current_balance, currency, icon, color, is_default, is_archived, exclude_from_total, version)
                VALUES (?, ?, ?, ?, ?, ?, 'COP', ?, ?, ?, false, false, 0)
                ON CONFLICT (id) DO UPDATE
                SET name = EXCLUDED.name,
                    current_balance = EXCLUDED.current_balance,
                    updated_at = now()
                """, id, demoUserId, name, type, balance, balance, icon, color, isDefault);
    }

    private void seedCategories() {
        upsertCategory(SALARY_CATEGORY_ID, "Salario", "INCOME", "#10b981", "briefcase");
        upsertCategory(FOOD_CATEGORY_ID, "Comida", "EXPENSE", "#f97316", "utensils");
        upsertCategory(TRANSPORT_CATEGORY_ID, "Transporte", "EXPENSE", "#3b82f6", "car");
        upsertCategory(SUBSCRIPTION_CATEGORY_ID, "Suscripciones", "EXPENSE", "#8b5cf6", "phone");
    }

    private void upsertCategory(UUID id, String name, String type, String color, String icon) {
        jdbcTemplate.update("""
                INSERT INTO categories (id, user_id, name, type, color, icon, is_deleted)
                VALUES (?, ?, ?, ?, ?, ?, false)
                ON CONFLICT (id) DO UPDATE
                SET name = EXCLUDED.name,
                    color = EXCLUDED.color,
                    icon = EXCLUDED.icon,
                    updated_at = now()
                """, id, demoUserId, name, type, color, icon);
    }

    private void seedTransactions() {
        insertTransaction(UUID.fromString("00000000-0000-4000-8000-000000000701"), "INCOME", 2_800_000, BANK_ACCOUNT_ID, SALARY_CATEGORY_ID, "Salario mensual", OffsetDateTime.now().minusDays(8));
        insertTransaction(UUID.fromString("00000000-0000-4000-8000-000000000702"), "EXPENSE", 86_500, CASH_ACCOUNT_ID, FOOD_CATEGORY_ID, "Mercado semanal", OffsetDateTime.now().minusDays(5));
        insertTransaction(UUID.fromString("00000000-0000-4000-8000-000000000703"), "EXPENSE", 18_000, CASH_ACCOUNT_ID, TRANSPORT_CATEGORY_ID, "Transporte", OffsetDateTime.now().minusDays(2));
    }

    private void insertTransaction(UUID id, String type, long amount, UUID accountId, UUID categoryId, String description, OffsetDateTime occurredOn) {
        jdbcTemplate.update("""
                INSERT INTO transactions (id, user_id, type, amount, currency, account_id, category_id, occurred_on, description, version)
                VALUES (?, ?, ?, ?, 'COP', ?, ?, ?, ?, 0)
                ON CONFLICT (id) DO NOTHING
                """, id, demoUserId, type, amount, accountId, categoryId, occurredOn, description);
    }

    private void seedBudget() {
        jdbcTemplate.update("""
                INSERT INTO budgets (id, user_id, category_id, limit_amount)
                VALUES (?, ?, ?, 600000)
                ON CONFLICT (id) DO UPDATE
                SET limit_amount = EXCLUDED.limit_amount,
                    updated_at = now()
                """, BUDGET_ID, demoUserId, FOOD_CATEGORY_ID);
    }

    private void seedRecurringTransaction() {
        jdbcTemplate.update("""
                INSERT INTO recurring_transactions (id, user_id, account_id, category_id, type, amount, currency, description, frequency, next_due_date, is_active)
                VALUES (?, ?, ?, ?, 'EXPENSE', 120000, 'COP', 'Ahorro semanal', 'WEEKLY', ?, true)
                ON CONFLICT (id) DO UPDATE
                SET next_due_date = EXCLUDED.next_due_date,
                    updated_at = now()
                """, RECURRING_ID, demoUserId, BANK_ACCOUNT_ID, TRANSPORT_CATEGORY_ID, LocalDate.now().plusDays(7));
    }

    private void seedSubscription() {
        jdbcTemplate.update("""
                INSERT INTO subscriptions (id, user_id, account_id, category_id, name, amount, currency, frequency, next_due_date, reminder_days_before, auto_renew, status)
                VALUES (?, ?, ?, ?, 'Spotify', 16900, 'COP', 'MONTHLY', ?, 3, true, 'ACTIVE')
                ON CONFLICT (id) DO UPDATE
                SET next_due_date = EXCLUDED.next_due_date,
                    updated_at = now()
                """, SUBSCRIPTION_ID, demoUserId, BANK_ACCOUNT_ID, SUBSCRIPTION_CATEGORY_ID, LocalDate.now().plusDays(12));
    }

    private void seedDebt() {
        jdbcTemplate.update("""
                INSERT INTO debts (id, user_id, direction, counterparty, description, original_amount, outstanding_amount, currency, account_id, due_date, status)
                VALUES (?, ?, 'OWED_TO_ME', 'Carlos', 'Prestamo personal', 150000, 90000, 'COP', ?, ?, 'OPEN')
                ON CONFLICT (id) DO UPDATE
                SET outstanding_amount = EXCLUDED.outstanding_amount,
                    updated_at = now()
                """, DEBT_ID, demoUserId, CASH_ACCOUNT_ID, LocalDate.now().plusDays(20));
    }

    private void seedNotification() {
        jdbcTemplate.update("""
                INSERT INTO notifications (user_id, type, title, body, metadata)
                SELECT ?, 'DEMO_READY', 'Demo lista', 'Puedes probar transacciones, presupuestos, recurrentes, suscripciones y exportacion CSV.', '{"source":"demo-seed"}'::jsonb
                WHERE NOT EXISTS (
                    SELECT 1 FROM notifications WHERE user_id = ? AND type = 'DEMO_READY'
                )
                """, demoUserId, demoUserId);
    }
}
