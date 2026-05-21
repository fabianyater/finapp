package com.fyr.finapp.domain.spi.auth;

public interface IPasswordResetDeliveryRepository {
    void send(String email, String token);
}
