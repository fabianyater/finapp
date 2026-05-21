package com.fyr.finapp.domain.model.subscription;

import java.util.UUID;

public record SubscriptionPaymentId(UUID value) {
    public SubscriptionPaymentId {
        if (value == null) {
            throw new IllegalArgumentException("SubscriptionPaymentId cannot be null");
        }
    }

    public static SubscriptionPaymentId generate() {
        return new SubscriptionPaymentId(UUID.randomUUID());
    }

    public static SubscriptionPaymentId of(String value) {
        return new SubscriptionPaymentId(UUID.fromString(value));
    }
}
