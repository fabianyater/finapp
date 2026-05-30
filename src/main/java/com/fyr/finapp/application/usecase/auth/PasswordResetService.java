package com.fyr.finapp.application.usecase.auth;

import com.fyr.finapp.domain.api.auth.RequestPasswordResetUseCase;
import com.fyr.finapp.domain.api.auth.ResetPasswordUseCase;
import com.fyr.finapp.domain.exception.ValidationException;
import com.fyr.finapp.domain.model.user.exception.UserErrorCode;
import com.fyr.finapp.domain.model.user.vo.Email;
import com.fyr.finapp.domain.model.user.vo.PlainPassword;
import com.fyr.finapp.domain.spi.auth.IEncryptionRepository;
import com.fyr.finapp.domain.spi.auth.IPasswordResetDeliveryRepository;
import com.fyr.finapp.domain.spi.auth.IPasswordResetTokenRepository;
import com.fyr.finapp.domain.spi.event.IEventPublisher;
import com.fyr.finapp.domain.spi.user.IUserRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.OffsetDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Map;

public class PasswordResetService implements RequestPasswordResetUseCase, ResetPasswordUseCase {
    private static final int TOKEN_BYTES = 32;
    private static final long TOKEN_TTL_HOURS = 1;

    private final IUserRepository userRepository;
    private final IEncryptionRepository encryptionRepository;
    private final IPasswordResetTokenRepository tokenRepository;
    private final IPasswordResetDeliveryRepository deliveryRepository;
    private final IEventPublisher eventPublisher;
    private final SecureRandom secureRandom = new SecureRandom();

    public PasswordResetService(
            IUserRepository userRepository,
            IEncryptionRepository encryptionRepository,
            IPasswordResetTokenRepository tokenRepository,
            IPasswordResetDeliveryRepository deliveryRepository) {
        this(userRepository, encryptionRepository, tokenRepository, deliveryRepository,
                (eventType, aggregateType, aggregateId, payload) ->
                        deliveryRepository.send(payload.get("email").toString(), payload.get("token").toString()));
    }

    public PasswordResetService(
            IUserRepository userRepository,
            IEncryptionRepository encryptionRepository,
            IPasswordResetTokenRepository tokenRepository,
            IPasswordResetDeliveryRepository deliveryRepository,
            IEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.encryptionRepository = encryptionRepository;
        this.tokenRepository = tokenRepository;
        this.deliveryRepository = deliveryRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void request(String email) {
        var normalizedEmail = new Email(email).value();
        var user = userRepository.findByEmail(normalizedEmail);
        if (user.isEmpty()) {
            return;
        }

        var rawToken = newToken();
        tokenRepository.invalidateActiveFor(user.get().getId());
        var expiresAt = OffsetDateTime.now().plusHours(TOKEN_TTL_HOURS);
        tokenRepository.save(user.get().getId(), hash(rawToken), expiresAt);
        eventPublisher.publish(
                "PasswordResetRequested",
                "User",
                user.get().getId().value().toString(),
                Map.of(
                        "userId", user.get().getId().value().toString(),
                        "email", user.get().getEmail().value(),
                        "token", rawToken,
                        "expiresAt", expiresAt.toString()
                )
        );
    }

    @Override
    public void reset(ResetPasswordCommand command) {
        if (command.token() == null || command.token().isBlank()) {
            throw invalidToken();
        }

        var now = OffsetDateTime.now();
        var token = tokenRepository.findActiveByHash(hash(command.token().trim()), now)
                .orElseThrow(PasswordResetService::invalidToken);
        var user = userRepository.getUserById(token.userId());
        if (user == null) {
            throw invalidToken();
        }

        var password = new PlainPassword(command.password());
        user.setPasswordHash(encryptionRepository.encode(password.value()));
        userRepository.save(user);
        userRepository.clearRefreshToken(user.getId());
        tokenRepository.markUsed(token.id(), now);
    }

    private String newToken() {
        var bytes = new byte[TOKEN_BYTES];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String hash(String token) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("SHA-256 unavailable", ex);
        }
    }

    private static ValidationException invalidToken() {
        return new ValidationException("Password reset token is invalid or expired", UserErrorCode.PASSWORD_RESET_TOKEN_INVALID);
    }
}
