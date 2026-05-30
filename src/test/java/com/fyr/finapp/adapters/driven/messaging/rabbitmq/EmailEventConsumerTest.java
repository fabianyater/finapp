package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

import com.fyr.finapp.domain.spi.auth.IEmailVerificationDeliveryRepository;
import com.fyr.finapp.domain.spi.auth.IPasswordResetDeliveryRepository;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class EmailEventConsumerTest {

    private final IPasswordResetDeliveryRepository passwordResetDeliveryRepository =
            mock(IPasswordResetDeliveryRepository.class);
    private final IEmailVerificationDeliveryRepository emailVerificationDeliveryRepository =
            mock(IEmailVerificationDeliveryRepository.class);
    private final EmailEventConsumer consumer = new EmailEventConsumer(
            passwordResetDeliveryRepository,
            emailVerificationDeliveryRepository);

    @Test
    void shouldSendPasswordResetEmail() {
        consumer.handleEmailEvent(Map.of(
                "id", "evt-1",
                "eventType", "PasswordResetRequested",
                "payload", Map.of("email", "user@example.com", "token", "raw-token")
        ));

        verify(passwordResetDeliveryRepository).send("user@example.com", "raw-token");
    }

    @Test
    void shouldSendEmailVerification() {
        consumer.handleEmailEvent(Map.of(
                "id", "evt-2",
                "eventType", "EmailVerificationRequested",
                "payload", Map.of("email", "user@example.com", "token", "verify-token")
        ));

        verify(emailVerificationDeliveryRepository).send("user@example.com", "verify-token");
    }
}
