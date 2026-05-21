package com.fyr.finapp.domain.model.subscription;

import com.fyr.finapp.domain.exception.ValidationException;

import java.util.UUID;

public record SubscriptionId(UUID value) {
    public SubscriptionId {
        if (value == null) {
            throw new ValidationException("Subscription ID cannot be null", null);
        }
    }

    public static SubscriptionId generate() {
        return new SubscriptionId(UUID.randomUUID());
    }

    public static SubscriptionId of(String value) {
        try {
            return new SubscriptionId(UUID.fromString(value));
        } catch (IllegalArgumentException e) {
            throw new ValidationException("Invalid subscription ID: " + value, null);
        }
    }
}
