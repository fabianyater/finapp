package com.fyr.finapp.adapters.driving.http.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record SubscriptionRequest(
        @NotBlank String name,
        @NotBlank String accountId,
        @NotBlank String categoryId,
        @NotNull @Positive Long amount,
        @NotBlank String frequency,
        @NotBlank String nextDueDate,
        @PositiveOrZero Integer reminderDaysBefore,
        Boolean autoRenew
) {}
