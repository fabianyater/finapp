package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.domain.api.subscription.ListSubscriptionsUseCase;
import com.fyr.finapp.domain.model.subscription.Subscription;
import com.fyr.finapp.domain.spi.auth.IAuthenticationRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;

import java.util.List;

public class ListSubscriptionsService implements ListSubscriptionsUseCase {
    private final IAuthenticationRepository authenticationRepository;
    private final ISubscriptionRepository subscriptionRepository;

    public ListSubscriptionsService(
            IAuthenticationRepository authenticationRepository,
            ISubscriptionRepository subscriptionRepository) {
        this.authenticationRepository = authenticationRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public List<Subscription> list() {
        return subscriptionRepository.findAllByUserId(authenticationRepository.getCurrentUserId());
    }
}
