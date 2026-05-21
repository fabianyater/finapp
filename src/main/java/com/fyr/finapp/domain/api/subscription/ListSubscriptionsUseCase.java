package com.fyr.finapp.domain.api.subscription;

import com.fyr.finapp.domain.model.subscription.Subscription;

import java.util.List;

public interface ListSubscriptionsUseCase {
    List<Subscription> list();
}
