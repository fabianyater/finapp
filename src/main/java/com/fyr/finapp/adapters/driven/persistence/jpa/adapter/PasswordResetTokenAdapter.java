package com.fyr.finapp.adapters.driven.persistence.jpa.adapter;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.PasswordResetTokenEntity;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.PasswordResetTokenJpaRepository;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.spi.auth.IPasswordResetTokenRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class PasswordResetTokenAdapter implements IPasswordResetTokenRepository {
    private final PasswordResetTokenJpaRepository repository;
    private final EntityManager entityManager;

    @Override
    public void invalidateActiveFor(UserId userId) {
        repository.invalidateActiveFor(userId.value(), OffsetDateTime.now());
    }

    @Override
    public void save(UserId userId, String tokenHash, OffsetDateTime expiresAt) {
        var entity = new PasswordResetTokenEntity();
        entity.setUser(entityManager.getReference(com.fyr.finapp.adapters.driven.persistence.jpa.entity.UserEntity.class, userId.value()));
        entity.setTokenHash(tokenHash);
        entity.setExpiresAt(expiresAt);
        repository.save(entity);
    }

    @Override
    public Optional<PasswordResetToken> findActiveByHash(String tokenHash, OffsetDateTime now) {
        return repository.findActiveByHash(tokenHash, now)
                .map(entity -> new PasswordResetToken(entity.getId().toString(), new UserId(entity.getUser().getId())));
    }

    @Override
    public void markUsed(String id, OffsetDateTime usedAt) {
        repository.findById(UUID.fromString(id)).ifPresent(entity -> {
            entity.setUsedAt(usedAt);
            repository.save(entity);
        });
    }
}
