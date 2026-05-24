package com.fyr.finapp.adapters.driving.http.dto;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.DebtPaymentEntity;

public record DebtPaymentResponse(
        String id,
        String debtId,
        String accountId,
        String transactionId,
        Long amount,
        String currency,
        String paidOn,
        String note,
        String createdAt
) {
    public static DebtPaymentResponse from(DebtPaymentEntity entity) {
        return new DebtPaymentResponse(
                entity.getId().toString(),
                entity.getDebt().getId().toString(),
                entity.getAccount() != null ? entity.getAccount().getId().toString() : null,
                entity.getTransaction() != null ? entity.getTransaction().getId().toString() : null,
                entity.getAmount(),
                entity.getCurrency(),
                entity.getPaidOn().toString(),
                entity.getNote(),
                entity.getCreatedAt().toString()
        );
    }
}
