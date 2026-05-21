package com.fyr.finapp.domain.model.subscription;

import com.fyr.finapp.domain.model.transaction.TransactionId;
import com.fyr.finapp.domain.shared.vo.Money;

import java.time.Instant;
import java.time.LocalDate;

public class SubscriptionPayment {
    private final SubscriptionPaymentId id;
    private final SubscriptionId subscriptionId;
    private final TransactionId transactionId;
    private final LocalDate dueDate;
    private final LocalDate paidDate;
    private final Money amount;
    private final Instant createdAt;

    private SubscriptionPayment(
            SubscriptionPaymentId id,
            SubscriptionId subscriptionId,
            TransactionId transactionId,
            LocalDate dueDate,
            LocalDate paidDate,
            Money amount,
            Instant createdAt
    ) {
        this.id = id;
        this.subscriptionId = subscriptionId;
        this.transactionId = transactionId;
        this.dueDate = dueDate;
        this.paidDate = paidDate;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    public static SubscriptionPayment paid(
            SubscriptionId subscriptionId,
            TransactionId transactionId,
            LocalDate dueDate,
            LocalDate paidDate,
            Money amount
    ) {
        return new SubscriptionPayment(
                SubscriptionPaymentId.generate(), subscriptionId, transactionId,
                dueDate, paidDate, amount, Instant.now()
        );
    }

    public static SubscriptionPayment reconstruct(
            SubscriptionPaymentId id,
            SubscriptionId subscriptionId,
            TransactionId transactionId,
            LocalDate dueDate,
            LocalDate paidDate,
            Money amount,
            Instant createdAt
    ) {
        return new SubscriptionPayment(id, subscriptionId, transactionId, dueDate, paidDate, amount, createdAt);
    }

    public SubscriptionPaymentId getId() { return id; }
    public SubscriptionId getSubscriptionId() { return subscriptionId; }
    public TransactionId getTransactionId() { return transactionId; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getPaidDate() { return paidDate; }
    public Money getAmount() { return amount; }
    public Instant getCreatedAt() { return createdAt; }
}
