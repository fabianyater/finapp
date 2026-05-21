package com.fyr.finapp.adapters.driven.persistence.jpa.repository;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.PasswordResetTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface PasswordResetTokenJpaRepository extends JpaRepository<PasswordResetTokenEntity, UUID> {
    @Query("""
            SELECT t FROM PasswordResetTokenEntity t
            WHERE t.tokenHash = :tokenHash
              AND t.usedAt IS NULL
              AND t.expiresAt > :now
            """)
    Optional<PasswordResetTokenEntity> findActiveByHash(
            @Param("tokenHash") String tokenHash,
            @Param("now") OffsetDateTime now);

    @Modifying
    @Query("""
            UPDATE PasswordResetTokenEntity t
               SET t.usedAt = :now
             WHERE t.user.id = :userId
               AND t.usedAt IS NULL
               AND t.expiresAt > :now
            """)
    void invalidateActiveFor(@Param("userId") UUID userId, @Param("now") OffsetDateTime now);
}
