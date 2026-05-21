package com.fyr.finapp.domain.model.subscription;

import com.fyr.finapp.domain.exception.ValidationException;
import com.fyr.finapp.domain.model.account.vo.AccountId;
import com.fyr.finapp.domain.model.category.vo.CategoryId;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.shared.vo.Money;
import com.fyr.finapp.domain.shared.vo.RecurringFrequency;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Objects;

public class Subscription {
    private final SubscriptionId id;
    private final UserId userId;
    private AccountId accountId;
    private CategoryId categoryId;
    private String name;
    private Money amount;
    private RecurringFrequency frequency;
    private LocalDate nextDueDate;
    private LocalDate lastPaidDate;
    private LocalDate lastReminderForDueDate;
    private int reminderDaysBefore;
    private boolean autoRenew;
    private SubscriptionStatus status;
    private final Instant createdAt;
    private Instant updatedAt;
    private Instant deletedAt;

    private Subscription(
            SubscriptionId id,
            UserId userId,
            AccountId accountId,
            CategoryId categoryId,
            String name,
            Money amount,
            RecurringFrequency frequency,
            LocalDate nextDueDate,
            LocalDate lastPaidDate,
            LocalDate lastReminderForDueDate,
            int reminderDaysBefore,
            boolean autoRenew,
            SubscriptionStatus status,
            Instant createdAt,
            Instant updatedAt,
            Instant deletedAt
    ) {
        this.id = id;
        this.userId = userId;
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.name = name;
        this.amount = amount;
        this.frequency = frequency;
        this.nextDueDate = nextDueDate;
        this.lastPaidDate = lastPaidDate;
        this.lastReminderForDueDate = lastReminderForDueDate;
        this.reminderDaysBefore = reminderDaysBefore;
        this.autoRenew = autoRenew;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static Subscription create(
            UserId userId,
            AccountId accountId,
            CategoryId categoryId,
            String name,
            Money amount,
            RecurringFrequency frequency,
            LocalDate nextDueDate,
            int reminderDaysBefore,
            boolean autoRenew
    ) {
        validate(name, amount, nextDueDate, reminderDaysBefore);
        var now = Instant.now();
        return new Subscription(
                SubscriptionId.generate(), userId, accountId, categoryId, name.trim(), amount,
                frequency, nextDueDate, null, null, reminderDaysBefore, autoRenew,
                SubscriptionStatus.ACTIVE, now, now, null
        );
    }

    public static Subscription reconstruct(
            SubscriptionId id,
            UserId userId,
            AccountId accountId,
            CategoryId categoryId,
            String name,
            Money amount,
            RecurringFrequency frequency,
            LocalDate nextDueDate,
            LocalDate lastPaidDate,
            LocalDate lastReminderForDueDate,
            int reminderDaysBefore,
            boolean autoRenew,
            SubscriptionStatus status,
            Instant createdAt,
            Instant updatedAt,
            Instant deletedAt
    ) {
        return new Subscription(
                id, userId, accountId, categoryId, name, amount, frequency, nextDueDate,
                lastPaidDate, lastReminderForDueDate, reminderDaysBefore, autoRenew, status,
                createdAt, updatedAt, deletedAt
        );
    }

    public void update(
            AccountId accountId,
            CategoryId categoryId,
            String name,
            Money amount,
            RecurringFrequency frequency,
            LocalDate nextDueDate,
            int reminderDaysBefore,
            boolean autoRenew
    ) {
        validate(name, amount, nextDueDate, reminderDaysBefore);
        this.accountId = accountId;
        this.categoryId = categoryId;
        this.name = name.trim();
        this.amount = amount;
        this.frequency = frequency;
        this.nextDueDate = nextDueDate;
        this.reminderDaysBefore = reminderDaysBefore;
        this.autoRenew = autoRenew;
        this.updatedAt = Instant.now();
    }

    public void markPaid(LocalDate paidDate) {
        this.lastPaidDate = paidDate;
        do {
            this.nextDueDate = frequency.nextDate(this.nextDueDate);
        } while (!this.nextDueDate.isAfter(paidDate));
        this.updatedAt = Instant.now();
    }

    public boolean shouldRemindOn(LocalDate today) {
        return status == SubscriptionStatus.ACTIVE
                && !isDeleted()
                && !Objects.equals(lastReminderForDueDate, nextDueDate)
                && !nextDueDate.minusDays(reminderDaysBefore).isAfter(today)
                && !nextDueDate.isBefore(today);
    }

    public void markReminderSent() {
        this.lastReminderForDueDate = nextDueDate;
        this.updatedAt = Instant.now();
    }

    public void changeStatus(SubscriptionStatus status) {
        this.status = status;
        this.updatedAt = Instant.now();
    }

    public void softDelete() {
        this.deletedAt = Instant.now();
        this.updatedAt = Instant.now();
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    private static void validate(String name, Money amount, LocalDate nextDueDate, int reminderDaysBefore) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Subscription name cannot be empty", null);
        }
        if (amount == null || amount.isNegative() || amount.isZero()) {
            throw new ValidationException("Subscription amount must be positive", null);
        }
        if (nextDueDate == null) {
            throw new ValidationException("Subscription next due date is required", null);
        }
        if (reminderDaysBefore < 0) {
            throw new ValidationException("Reminder days before cannot be negative", null);
        }
    }

    public SubscriptionId getId() { return id; }
    public UserId getUserId() { return userId; }
    public AccountId getAccountId() { return accountId; }
    public CategoryId getCategoryId() { return categoryId; }
    public String getName() { return name; }
    public Money getAmount() { return amount; }
    public RecurringFrequency getFrequency() { return frequency; }
    public LocalDate getNextDueDate() { return nextDueDate; }
    public LocalDate getLastPaidDate() { return lastPaidDate; }
    public LocalDate getLastReminderForDueDate() { return lastReminderForDueDate; }
    public int getReminderDaysBefore() { return reminderDaysBefore; }
    public boolean isAutoRenew() { return autoRenew; }
    public SubscriptionStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
}
