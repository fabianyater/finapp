package com.fyr.finapp.adapters.driven.persistence.jpa.repository;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.DebtPaymentEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DebtPaymentJpaRepository extends JpaRepository<DebtPaymentEntity, UUID> {
    List<DebtPaymentEntity> findAllByDebt_IdAndDebt_User_IdOrderByPaidOnDescCreatedAtDesc(UUID debtId, UUID userId);
}
