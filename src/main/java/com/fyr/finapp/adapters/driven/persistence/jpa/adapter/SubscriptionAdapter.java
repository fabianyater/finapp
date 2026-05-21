package com.fyr.finapp.adapters.driven.persistence.jpa.adapter;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.*;
import com.fyr.finapp.adapters.driven.persistence.jpa.mapper.ISubscriptionMapper;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.SubscriptionJpaRepository;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.SubscriptionPaymentJpaRepository;
import com.fyr.finapp.domain.model.subscription.*;
import com.fyr.finapp.domain.model.transaction.TransactionId;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.shared.vo.Money;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

@RequiredArgsConstructor
public class SubscriptionAdapter implements ISubscriptionRepository {
    private final ISubscriptionMapper mapper;
    private final SubscriptionJpaRepository subscriptionJpaRepository;
    private final SubscriptionPaymentJpaRepository paymentJpaRepository;
    private final EntityManager entityManager;

    @Override
    public void save(Subscription subscription) {
        var entity = entityManager.find(SubscriptionEntity.class, subscription.getId().value());
        if (entity == null) {
            entity = new SubscriptionEntity();
            entity.setId(subscription.getId().value());
        }
        mapper.updateEntityFromDomain(subscription, entity);
        entity.setUser(entityManager.getReference(UserEntity.class, subscription.getUserId().value()));
        entity.setAccount(entityManager.getReference(AccountEntity.class, subscription.getAccountId().value()));
        entity.setCategory(entityManager.getReference(CategoryEntity.class, subscription.getCategoryId().value()));
        subscriptionJpaRepository.save(entity);
    }

    @Override
    public Optional<Subscription> findById(SubscriptionId id, UserId userId) {
        return subscriptionJpaRepository.findByIdAndUser_Id(id.value(), userId.value())
                .map(mapper::toDomain);
    }

    @Override
    public List<Subscription> findAllByUserId(UserId userId) {
        return subscriptionJpaRepository.findAllByUser_Id(userId.value())
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<Subscription> findReminderCandidates(LocalDate today) {
        return subscriptionJpaRepository.findReminderCandidates(today)
                .stream().map(mapper::toDomain).toList();
    }

    @Override
    public void savePayment(SubscriptionPayment payment) {
        var entity = new SubscriptionPaymentEntity();
        entity.setId(payment.getId().value());
        entity.setSubscription(entityManager.getReference(SubscriptionEntity.class, payment.getSubscriptionId().value()));
        entity.setTransaction(payment.getTransactionId() != null
                ? entityManager.getReference(TransactionEntity.class, payment.getTransactionId().value())
                : null);
        entity.setDueDate(payment.getDueDate());
        entity.setPaidDate(payment.getPaidDate());
        entity.setAmount(payment.getAmount().amount());
        entity.setCurrency(payment.getAmount().currency().code());
        entity.setCreatedAt(OffsetDateTime.ofInstant(payment.getCreatedAt(), ZoneOffset.UTC));
        paymentJpaRepository.save(entity);
    }

    @Override
    public List<SubscriptionPayment> findPayments(SubscriptionId id, UserId userId) {
        return paymentJpaRepository
                .findAllBySubscription_IdAndSubscription_User_IdOrderByPaidDateDescCreatedAtDesc(id.value(), userId.value())
                .stream()
                .map(entity -> SubscriptionPayment.reconstruct(
                        SubscriptionPaymentId.of(entity.getId().toString()),
                        SubscriptionId.of(entity.getSubscription().getId().toString()),
                        entity.getTransaction() != null
                                ? TransactionId.of(entity.getTransaction().getId().toString())
                                : null,
                        entity.getDueDate(),
                        entity.getPaidDate(),
                        Money.of(entity.getAmount(), entity.getCurrency()),
                        entity.getCreatedAt().toInstant()
                ))
                .toList();
    }
}
