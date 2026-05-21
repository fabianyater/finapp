package com.fyr.finapp.adapters.driving.http.dto;

import com.fyr.finapp.adapters.driving.http.validation.messages.UserValidationMessages;
import jakarta.validation.constraints.NotBlank;

public record ResetPasswordRequest(
        @NotBlank(message = "Password reset token is required")
        String token,

        @NotBlank(message = UserValidationMessages.PASSWORD_REQUIRED)
        String password) {
}
