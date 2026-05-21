package com.fyr.finapp.application.usecase.auth;

import com.fyr.finapp.domain.model.user.User;
import com.fyr.finapp.domain.model.user.vo.Email;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.spi.auth.IEmailVerificationDeliveryRepository;
import com.fyr.finapp.domain.spi.auth.IEmailVerificationTokenRepository;
import com.fyr.finapp.domain.spi.user.IUserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class EmailVerificationServiceTest {
    private final IUserRepository userRepository = mock(IUserRepository.class);
    private final IEmailVerificationTokenRepository tokenRepository = mock(IEmailVerificationTokenRepository.class);
    private final IEmailVerificationDeliveryRepository deliveryRepository = mock(IEmailVerificationDeliveryRepository.class);
    private final EmailVerificationService service = new EmailVerificationService(
            userRepository,
            tokenRepository,
            deliveryRepository);

    @Test
    void requestShouldReturnSilentlyWhenEmailDoesNotExist() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        service.request("missing@example.com");

        verifyNoInteractions(tokenRepository, deliveryRepository);
    }

    @Test
    void requestShouldSkipVerifiedUsers() {
        var user = user(true);
        when(userRepository.findByEmail(user.getEmail().value())).thenReturn(Optional.of(user));

        service.request(user.getEmail().value());

        verifyNoInteractions(tokenRepository, deliveryRepository);
    }

    @Test
    void requestShouldStoreHashAndDeliverRawToken() {
        var user = user(false);
        when(userRepository.findByEmail(user.getEmail().value())).thenReturn(Optional.of(user));

        service.request(user.getEmail().value());

        var hash = ArgumentCaptor.forClass(String.class);
        var rawToken = ArgumentCaptor.forClass(String.class);
        verify(tokenRepository).invalidateActiveFor(user.getId());
        verify(tokenRepository).save(eq(user.getId()), hash.capture(), any());
        verify(deliveryRepository).send(eq(user.getEmail().value()), rawToken.capture());
        assertNotEquals(rawToken.getValue(), hash.getValue());
    }

    @Test
    void verifyShouldActivateUserAndConsumeToken() {
        var user = user(false);
        when(tokenRepository.findActiveByHash(any(), any()))
                .thenReturn(Optional.of(new IEmailVerificationTokenRepository.EmailVerificationToken(
                        "4569eeb1-cdd3-4ae4-b8d5-f7bdf756b074",
                        user.getId())));
        when(userRepository.getUserById(user.getId())).thenReturn(user);

        service.verify("raw-token");

        assertTrue(user.isEmailVerified());
        verify(userRepository).save(user);
        verify(tokenRepository).markUsed(eq("4569eeb1-cdd3-4ae4-b8d5-f7bdf756b074"), any(OffsetDateTime.class));
    }

    private User user(boolean verified) {
        var user = new User();
        user.setId(new UserId(UUID.randomUUID()));
        user.setEmail(new Email("user@example.com"));
        user.setEmailVerified(verified);
        return user;
    }
}
