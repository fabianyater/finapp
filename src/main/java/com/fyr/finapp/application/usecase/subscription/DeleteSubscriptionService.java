package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.domain.api.subscription.DeleteSubscriptionUseCase;
import com.fyr.finapp.domain.exception.NotFoundException;
import com.fyr.finapp.domain.model.subscription.SubscriptionId;
import com.fyr.finapp.domain.spi.auth.IAuthenticationRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;
import jakarta.transaction.Transactional;

public class DeleteSubscriptionService implements DeleteSubscriptionUseCase {
    private final IAuthenticationRepository authenticationRepository;
    private final ISubscriptionRepository subscriptionRepository;

    public DeleteSubscriptionService(
            IAuthenticationRepository authenticationRepository,
            ISubscriptionRepository subscriptionRepository) {
        this.authenticationRepository = authenticationRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    @Transactional
    public void delete(String id) {
        var userId = authenticationRepository.getCurrentUserId();
        var subscription = subscriptionRepository.findById(SubscriptionId.of(id), userId)
                .orElseThrow(() -> new NotFoundException("Subscription not found", null));
        subscription.softDelete();
        subscriptionRepository.save(subscription);
    }
}
