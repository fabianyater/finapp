package com.fyr.finapp.adapters.driving.http.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DebtPaymentRequest(
        @NotNull @Positive Long amount,
        String accountId,
        String paidOn,
        String note
) {
}
