package com.fyr.finapp.adapters.driving.http.dto;

import com.fyr.finapp.adapters.driving.http.validation.messages.UserValidationMessages;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RequestPasswordResetRequest(
        @NotBlank(message = UserValidationMessages.EMAIL_REQUIRED)
        @Email(message = UserValidationMessages.EMAIL_INVALID)
        String email) {
}
