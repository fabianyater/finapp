package com.fyr.finapp.application.usecase.auth;

import com.fyr.finapp.domain.api.auth.RequestEmailVerificationUseCase;
import com.fyr.finapp.domain.api.auth.VerifyEmailUseCase;
import com.fyr.finapp.domain.exception.ValidationException;
import com.fyr.finapp.domain.model.user.exception.UserErrorCode;
import com.fyr.finapp.domain.model.user.vo.Email;
import com.fyr.finapp.domain.spi.auth.IEmailVerificationDeliveryRepository;
import com.fyr.finapp.domain.spi.auth.IEmailVerificationTokenRepository;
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

public class EmailVerificationService implements RequestEmailVerificationUseCase, VerifyEmailUseCase {
    private static final int TOKEN_BYTES = 32;
    private static final long TOKEN_TTL_HOURS = 24;

    private final IUserRepository userRepository;
    private final IEmailVerificationTokenRepository tokenRepository;
    private final IEmailVerificationDeliveryRepository deliveryRepository;
    private final IEventPublisher eventPublisher;
    private final SecureRandom secureRandom = new SecureRandom();

    public EmailVerificationService(
            IUserRepository userRepository,
            IEmailVerificationTokenRepository tokenRepository,
            IEmailVerificationDeliveryRepository deliveryRepository) {
        this(userRepository, tokenRepository, deliveryRepository,
                (eventType, aggregateType, aggregateId, payload) ->
                        deliveryRepository.send(payload.get("email").toString(), payload.get("token").toString()));
    }

    public EmailVerificationService(
            IUserRepository userRepository,
            IEmailVerificationTokenRepository tokenRepository,
            IEmailVerificationDeliveryRepository deliveryRepository,
            IEventPublisher eventPublisher) {
        this.userRepository = userRepository;
        this.tokenRepository = tokenRepository;
        this.deliveryRepository = deliveryRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public void request(String email) {
        var user = userRepository.findByEmail(new Email(email).value());
        if (user.isEmpty() || user.get().isEmailVerified()) {
            return;
        }

        var rawToken = newToken();
        tokenRepository.invalidateActiveFor(user.get().getId());
        var expiresAt = OffsetDateTime.now().plusHours(TOKEN_TTL_HOURS);
        tokenRepository.save(user.get().getId(), hash(rawToken), expiresAt);
        eventPublisher.publish(
                "EmailVerificationRequested",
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
    public void verify(String token) {
        if (token == null || token.isBlank()) {
            throw invalidToken();
        }

        var now = OffsetDateTime.now();
        var verificationToken = tokenRepository.findActiveByHash(hash(token.trim()), now)
                .orElseThrow(EmailVerificationService::invalidToken);
        var user = userRepository.getUserById(verificationToken.userId());
        if (user == null) {
            throw invalidToken();
        }

        user.setEmailVerified(true);
        userRepository.save(user);
        tokenRepository.markUsed(verificationToken.id(), now);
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
        return new ValidationException("Email verification token is invalid or expired", UserErrorCode.EMAIL_VERIFICATION_TOKEN_INVALID);
    }
}
