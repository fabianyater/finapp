package com.fyr.finapp.application.usecase.auth;

import com.fyr.finapp.domain.api.auth.ResetPasswordUseCase;
import com.fyr.finapp.domain.model.user.User;
import com.fyr.finapp.domain.model.user.vo.Email;
import com.fyr.finapp.domain.model.user.vo.PasswordHash;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.spi.auth.IEncryptionRepository;
import com.fyr.finapp.domain.spi.auth.IPasswordResetDeliveryRepository;
import com.fyr.finapp.domain.spi.auth.IPasswordResetTokenRepository;
import com.fyr.finapp.domain.spi.user.IUserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class PasswordResetServiceTest {
    private final IUserRepository userRepository = mock(IUserRepository.class);
    private final IEncryptionRepository encryptionRepository = mock(IEncryptionRepository.class);
    private final IPasswordResetTokenRepository tokenRepository = mock(IPasswordResetTokenRepository.class);
    private final IPasswordResetDeliveryRepository deliveryRepository = mock(IPasswordResetDeliveryRepository.class);
    private final PasswordResetService service = new PasswordResetService(
            userRepository,
            encryptionRepository,
            tokenRepository,
            deliveryRepository);

    @Test
    void requestShouldReturnSilentlyWhenEmailDoesNotExist() {
        when(userRepository.findByEmail("missing@example.com")).thenReturn(Optional.empty());

        service.request("missing@example.com");

        verify(tokenRepository, never()).save(any(), any(), any());
        verifyNoInteractions(deliveryRepository);
    }

    @Test
    void requestShouldStoreOnlyHashAndDeliverRawToken() {
        var user = user();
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
    void resetShouldUpdatePasswordAndConsumeToken() {
        var user = user();
        when(tokenRepository.findActiveByHash(any(), any()))
                .thenReturn(Optional.of(new IPasswordResetTokenRepository.PasswordResetToken("4569eeb1-cdd3-4ae4-b8d5-f7bdf756b074", user.getId())));
        when(userRepository.getUserById(user.getId())).thenReturn(user);
        when(encryptionRepository.encode("new-password-123")).thenReturn(new PasswordHash("hashed-password-value"));

        service.reset(new ResetPasswordUseCase.ResetPasswordCommand("raw-token", "new-password-123"));

        verify(userRepository).save(user);
        verify(userRepository).clearRefreshToken(user.getId());
        verify(tokenRepository).markUsed(eq("4569eeb1-cdd3-4ae4-b8d5-f7bdf756b074"), any(OffsetDateTime.class));
    }

    private User user() {
        var user = new User();
        user.setId(new UserId(UUID.randomUUID()));
        user.setEmail(new Email("user@example.com"));
        return user;
    }
}
