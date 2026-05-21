package com.fyr.finapp.adapters.driving.http.dto;

import com.fyr.finapp.domain.model.subscription.Subscription;

public record SubscriptionResponse(
        String id,
        String name,
        String accountId,
        String categoryId,
        Long amount,
        String currency,
        String frequency,
        String nextDueDate,
        String lastPaidDate,
        Integer reminderDaysBefore,
        boolean autoRenew,
        String status,
        String createdAt,
        String updatedAt
) {
    public static SubscriptionResponse from(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId().value().toString(),
                subscription.getName(),
                subscription.getAccountId().value().toString(),
                subscription.getCategoryId().value().toString(),
                subscription.getAmount().amount(),
                subscription.getAmount().currency().code(),
                subscription.getFrequency().name(),
                subscription.getNextDueDate().toString(),
                subscription.getLastPaidDate() != null ? subscription.getLastPaidDate().toString() : null,
                subscription.getReminderDaysBefore(),
                subscription.isAutoRenew(),
                subscription.getStatus().name(),
                subscription.getCreatedAt().toString(),
                subscription.getUpdatedAt().toString()
        );
    }
}
