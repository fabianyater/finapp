package com.fyr.finapp.adapters.driven.persistence.jpa.adapter;

import com.fyr.finapp.adapters.driven.persistence.jpa.entity.EmailVerificationTokenEntity;
import com.fyr.finapp.adapters.driven.persistence.jpa.entity.UserEntity;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.EmailVerificationTokenJpaRepository;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.spi.auth.IEmailVerificationTokenRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
public class EmailVerificationTokenAdapter implements IEmailVerificationTokenRepository {
    private final EmailVerificationTokenJpaRepository repository;
    private final EntityManager entityManager;

    @Override
    public void invalidateActiveFor(UserId userId) {
        repository.invalidateActiveFor(userId.value(), OffsetDateTime.now());
    }

    @Override
    public void save(UserId userId, String tokenHash, OffsetDateTime expiresAt) {
        var entity = new EmailVerificationTokenEntity();
        entity.setUser(entityManager.getReference(UserEntity.class, userId.value()));
        entity.setTokenHash(tokenHash);
        entity.setExpiresAt(expiresAt);
        repository.save(entity);
    }

    @Override
    public Optional<EmailVerificationToken> findActiveByHash(String tokenHash, OffsetDateTime now) {
        return repository.findActiveByHash(tokenHash, now)
                .map(entity -> new EmailVerificationToken(entity.getId().toString(), new UserId(entity.getUser().getId())));
    }

    @Override
    public void markUsed(String id, OffsetDateTime usedAt) {
        repository.findById(UUID.fromString(id)).ifPresent(entity -> {
            entity.setUsedAt(usedAt);
            repository.save(entity);
        });
    }
}
