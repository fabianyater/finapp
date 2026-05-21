package com.fyr.finapp.adapters.driven.persistence.jpa.repository;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.SubscriptionPaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubscriptionPaymentJpaRepository extends JpaRepository<SubscriptionPaymentEntity, UUID> {
    List<SubscriptionPaymentEntity> findAllBySubscription_IdAndSubscription_User_IdOrderByPaidDateDescCreatedAtDesc(
            UUID subscriptionId,
            UUID userId
    );
}
