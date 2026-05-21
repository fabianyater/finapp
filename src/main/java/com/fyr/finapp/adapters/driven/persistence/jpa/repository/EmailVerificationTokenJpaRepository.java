package com.fyr.finapp.adapters.driven.persistence.jpa.repository;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.EmailVerificationTokenEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface EmailVerificationTokenJpaRepository extends JpaRepository<EmailVerificationTokenEntity, UUID> {
    @Query("""
            SELECT t FROM EmailVerificationTokenEntity t
            WHERE t.tokenHash = :tokenHash
              AND t.usedAt IS NULL
              AND t.expiresAt > :now
            """)
    Optional<EmailVerificationTokenEntity> findActiveByHash(
            @Param("tokenHash") String tokenHash,
            @Param("now") OffsetDateTime now);

    @Modifying
    @Query("""
            UPDATE EmailVerificationTokenEntity t
               SET t.usedAt = :now
             WHERE t.user.id = :userId
               AND t.usedAt IS NULL
               AND t.expiresAt > :now
            """)
    void invalidateActiveFor(@Param("userId") UUID userId, @Param("now") OffsetDateTime now);
}
