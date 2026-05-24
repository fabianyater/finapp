package com.fyr.finapp.adapters.driving.http.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DebtRequest(
        @NotBlank String direction,
        @NotBlank String counterparty,
        @NotBlank String description,
        String note,
        @NotNull @Positive Long amount,
        String currency,
        String accountId,
        String dueDate
) {
}
