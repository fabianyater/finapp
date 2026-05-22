package com.fyr.finapp.adapters.driven.persistence.jpa.repository;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.SubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionEntity, UUID> {
    List<SubscriptionEntity> findAllByUser_Id(UUID userId);

    Optional<SubscriptionEntity> findByIdAndUser_Id(UUID id, UUID userId);

    long countByStatus(String status);

    @Query(value = """
            SELECT * FROM subscriptions
            WHERE status = 'ACTIVE'
              AND deleted_at IS NULL
              AND next_due_date >= :today
              AND next_due_date - reminder_days_before <= :today
              AND (last_reminder_for_due_date IS NULL OR last_reminder_for_due_date <> next_due_date)
            """, nativeQuery = true)
    List<SubscriptionEntity> findReminderCandidates(@Param("today") LocalDate today);
}
