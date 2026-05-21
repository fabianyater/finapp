package com.fyr.finapp.domain.spi.subscription;

import com.fyr.finapp.domain.model.subscription.Subscription;
import com.fyr.finapp.domain.model.subscription.SubscriptionId;
import com.fyr.finapp.domain.model.subscription.SubscriptionPayment;
import com.fyr.finapp.domain.model.user.vo.UserId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ISubscriptionRepository {
    void save(Subscription subscription);

    Optional<Subscription> findById(SubscriptionId id, UserId userId);

    List<Subscription> findAllByUserId(UserId userId);

    List<Subscription> findReminderCandidates(LocalDate today);

    void savePayment(SubscriptionPayment payment);

    List<SubscriptionPayment> findPayments(SubscriptionId id, UserId userId);
}
