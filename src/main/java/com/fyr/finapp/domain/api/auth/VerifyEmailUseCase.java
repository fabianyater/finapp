package com.fyr.finapp.domain.api.auth;

public interface VerifyEmailUseCase {
    void verify(String token);
}
