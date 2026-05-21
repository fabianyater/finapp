package com.fyr.finapp.domain.spi.auth;

import com.fyr.finapp.domain.model.user.vo.UserId;

import java.time.OffsetDateTime;
import java.util.Optional;

public interface IPasswordResetTokenRepository {
    void invalidateActiveFor(UserId userId);

    void save(UserId userId, String tokenHash, OffsetDateTime expiresAt);

    Optional<PasswordResetToken> findActiveByHash(String tokenHash, OffsetDateTime now);

    void markUsed(String id, OffsetDateTime usedAt);

    record PasswordResetToken(String id, UserId userId) {
    }
}
