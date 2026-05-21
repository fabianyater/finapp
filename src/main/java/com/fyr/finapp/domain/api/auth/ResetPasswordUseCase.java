package com.fyr.finapp.domain.api.auth;

public interface ResetPasswordUseCase {
    void reset(ResetPasswordCommand command);

    record ResetPasswordCommand(String token, String password) {
    }
}
