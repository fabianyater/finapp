package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.domain.api.subscription.ChangeSubscriptionStatusUseCase;
import com.fyr.finapp.domain.exception.NotFoundException;
import com.fyr.finapp.domain.model.subscription.SubscriptionId;
import com.fyr.finapp.domain.model.subscription.SubscriptionStatus;
import com.fyr.finapp.domain.spi.auth.IAuthenticationRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;
import jakarta.transaction.Transactional;

public class ChangeSubscriptionStatusService implements ChangeSubscriptionStatusUseCase {
    private final IAuthenticationRepository authenticationRepository;
    private final ISubscriptionRepository subscriptionRepository;

    public ChangeSubscriptionStatusService(
            IAuthenticationRepository authenticationRepository,
            ISubscriptionRepository subscriptionRepository) {
        this.authenticationRepository = authenticationRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    @Transactional
    public void change(String id, String status) {
        var userId = authenticationRepository.getCurrentUserId();
        var subscription = subscriptionRepository.findById(SubscriptionId.of(id), userId)
                .orElseThrow(() -> new NotFoundException("Subscription not found", null));
        subscription.changeStatus(SubscriptionStatus.fromString(status));
        subscriptionRepository.save(subscription);
    }
}
