package com.fyr.finapp.adapters.driven.persistence.jpa.repository;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.DebtEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DebtJpaRepository extends JpaRepository<DebtEntity, UUID> {
    List<DebtEntity> findAllByUser_IdOrderByCreatedAtDesc(UUID userId);

    Optional<DebtEntity> findByIdAndUser_Id(UUID id, UUID userId);
}
