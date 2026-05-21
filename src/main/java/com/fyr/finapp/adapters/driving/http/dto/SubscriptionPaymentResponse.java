package com.fyr.finapp.adapters.driving.http.dto;

import com.fyr.finapp.domain.model.subscription.SubscriptionPayment;

public record SubscriptionPaymentResponse(
        String id,
        String transactionId,
        String dueDate,
        String paidDate,
        Long amount,
        String currency,
        String createdAt
) {
    public static SubscriptionPaymentResponse from(SubscriptionPayment payment) {
        return new SubscriptionPaymentResponse(
                payment.getId().value().toString(),
                payment.getTransactionId() != null ? payment.getTransactionId().value().toString() : null,
                payment.getDueDate().toString(),
                payment.getPaidDate().toString(),
                payment.getAmount().amount(),
                payment.getAmount().currency().code(),
                payment.getCreatedAt().toString()
        );
    }
}
