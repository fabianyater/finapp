package com.fyr.finapp.domain.api.auth;

public interface RequestEmailVerificationUseCase {
    void request(String email);
}
