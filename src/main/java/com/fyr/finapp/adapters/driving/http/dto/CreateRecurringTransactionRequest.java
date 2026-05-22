package com.fyr.finapp.adapters.driving.http.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateRecurringTransactionRequest(
        @NotBlank(message = "Selecciona una cuenta.") String accountId,
        String toAccountId,
        String categoryId,
        @NotBlank(message = "Selecciona el tipo de transaccion.") String type,
        @NotNull(message = "Ingresa el monto.") @Positive(message = "El monto debe ser mayor a 0.") Long amount,
        @NotBlank(message = "Escribe una descripcion.") String description,
        String note,
        @NotBlank(message = "Selecciona una frecuencia.") String frequency,
        @NotBlank(message = "Selecciona la proxima fecha.") String nextDueDate
) {}
