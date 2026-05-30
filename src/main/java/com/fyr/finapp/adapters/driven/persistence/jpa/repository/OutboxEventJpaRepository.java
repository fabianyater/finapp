package com.fyr.finapp.adapters.driven.persistence.jpa.repository;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.OutboxEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

public interface OutboxEventJpaRepository extends JpaRepository<OutboxEventEntity, UUID> {

    @Query(value = """
            SELECT *
            FROM outbox_events
            WHERE status IN ('PENDING', 'FAILED')
              AND attempts < :maxAttempts
            ORDER BY created_at
            LIMIT :limit
            """, nativeQuery = true)
    List<OutboxEventEntity> findPublishable(@Param("limit") int limit, @Param("maxAttempts") int maxAttempts);

    @Modifying
    @Query("""
            UPDATE OutboxEventEntity e
            SET e.status = 'PUBLISHED',
                e.processedAt = :now,
                e.lastError = null
            WHERE e.id = :id
            """)
    void markPublished(@Param("id") UUID id, @Param("now") OffsetDateTime now);

    @Modifying
    @Query("""
            UPDATE OutboxEventEntity e
            SET e.status = 'FAILED',
                e.attempts = e.attempts + 1,
                e.lastError = :error
            WHERE e.id = :id
            """)
    void markFailed(@Param("id") UUID id, @Param("error") String error);
}
