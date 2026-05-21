package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.domain.api.subscription.ListSubscriptionPaymentsUseCase;
import com.fyr.finapp.domain.model.subscription.SubscriptionId;
import com.fyr.finapp.domain.model.subscription.SubscriptionPayment;
import com.fyr.finapp.domain.spi.auth.IAuthenticationRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;

import java.util.List;

public class ListSubscriptionPaymentsService implements ListSubscriptionPaymentsUseCase {
    private final IAuthenticationRepository authenticationRepository;
    private final ISubscriptionRepository subscriptionRepository;

    public ListSubscriptionPaymentsService(
            IAuthenticationRepository authenticationRepository,
            ISubscriptionRepository subscriptionRepository) {
        this.authenticationRepository = authenticationRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public List<SubscriptionPayment> list(String subscriptionId) {
        return subscriptionRepository.findPayments(
                SubscriptionId.of(subscriptionId),
                authenticationRepository.getCurrentUserId()
        );
    }
}
