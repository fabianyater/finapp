package com.fyr.finapp.adapters.driving.http.dto;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.DebtEntity;

public record DebtResponse(
        String id,
        String direction,
        String counterparty,
        String description,
        String note,
        Long originalAmount,
        Long outstandingAmount,
        String currency,
        String accountId,
        String initialTransactionId,
        String dueDate,
        String status,
        String createdAt,
        String updatedAt
) {
    public static DebtResponse from(DebtEntity entity) {
        return new DebtResponse(
                entity.getId().toString(),
                entity.getDirection(),
                entity.getCounterparty(),
                entity.getDescription(),
                entity.getNote(),
                entity.getOriginalAmount(),
                entity.getOutstandingAmount(),
                entity.getCurrency(),
                entity.getAccount() != null ? entity.getAccount().getId().toString() : null,
                entity.getInitialTransaction() != null ? entity.getInitialTransaction().getId().toString() : null,
                entity.getDueDate() != null ? entity.getDueDate().toString() : null,
                entity.getStatus(),
                entity.getCreatedAt().toString(),
                entity.getUpdatedAt().toString()
        );
    }
}
