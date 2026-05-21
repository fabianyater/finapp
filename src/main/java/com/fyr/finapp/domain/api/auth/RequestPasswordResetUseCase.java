package com.fyr.finapp.domain.api.auth;

public interface RequestPasswordResetUseCase {
    void request(String email);
}
