package com.fyr.finapp.domain.model.subscription;

import com.fyr.finapp.domain.exception.ValidationException;

public enum SubscriptionStatus {
    ACTIVE,
    PAUSED,
    CANCELED;

    public static SubscriptionStatus fromString(String value) {
        try {
            return SubscriptionStatus.valueOf(value.toUpperCase());
        } catch (IllegalArgumentException | NullPointerException e) {
            throw new ValidationException("Invalid subscription status: " + value, null);
        }
    }
}
