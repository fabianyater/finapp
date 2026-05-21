package com.fyr.finapp.domain.api.subscription;

public interface ChangeSubscriptionStatusUseCase {
    void change(String id, String status);
}
