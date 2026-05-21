package com.fyr.finapp.domain.spi.auth;

public interface IEmailVerificationDeliveryRepository {
    void send(String email, String token);
}
