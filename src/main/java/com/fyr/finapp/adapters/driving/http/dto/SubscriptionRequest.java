package com.fyr.finapp.adapters.driving.http.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public record SubscriptionRequest(
        @NotBlank(message = "Escribe el nombre de la suscripcion.") String name,
        @NotBlank(message = "Selecciona una cuenta.") String accountId,
        @NotBlank(message = "Selecciona una categoria de gasto.") String categoryId,
        @NotNull(message = "Ingresa el monto de la suscripcion.") @Positive(message = "El monto debe ser mayor a 0.") Long amount,
        @NotBlank(message = "Selecciona una frecuencia.") String frequency,
        @NotBlank(message = "Selecciona la proxima fecha de cobro.") String nextDueDate,
        @PositiveOrZero(message = "Los dias de aviso deben ser 0 o mas.") Integer reminderDaysBefore,
        Boolean autoRenew
) {}
