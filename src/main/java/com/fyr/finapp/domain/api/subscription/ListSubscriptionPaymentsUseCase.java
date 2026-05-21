package com.fyr.finapp.domain.api.subscription;

import com.fyr.finapp.domain.model.subscription.SubscriptionPayment;

import java.util.List;

public interface ListSubscriptionPaymentsUseCase {
    List<SubscriptionPayment> list(String subscriptionId);
}
