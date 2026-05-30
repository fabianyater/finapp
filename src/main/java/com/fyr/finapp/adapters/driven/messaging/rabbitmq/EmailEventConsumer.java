package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

import com.fyr.finapp.domain.spi.auth.IEmailVerificationDeliveryRepository;
import com.fyr.finapp.domain.spi.auth.IPasswordResetDeliveryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Profile("worker")
@ConditionalOnProperty(name = "finapp.events.rabbitmq.enabled", havingValue = "true")
public class EmailEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(EmailEventConsumer.class);

    private final IPasswordResetDeliveryRepository passwordResetDeliveryRepository;
    private final IEmailVerificationDeliveryRepository emailVerificationDeliveryRepository;

    public EmailEventConsumer(
            IPasswordResetDeliveryRepository passwordResetDeliveryRepository,
            IEmailVerificationDeliveryRepository emailVerificationDeliveryRepository) {
        this.passwordResetDeliveryRepository = passwordResetDeliveryRepository;
        this.emailVerificationDeliveryRepository = emailVerificationDeliveryRepository;
    }

    @RabbitListener(queues = RabbitMqEventNames.EMAIL_QUEUE)
    public void handleEmailEvent(Map<String, Object> event) {
        var eventType = stringValue(event.get("eventType"));
        var payload = payload(event);
        var email = stringValue(payload.get("email"));
        var token = stringValue(payload.get("token"));

        if (email.isBlank() || token.isBlank()) {
            log.warn("Skipping email event with missing email/token. type={} id={}", eventType, event.get("id"));
            return;
        }

        switch (eventType) {
            case "PasswordResetRequested" -> passwordResetDeliveryRepository.send(email, token);
            case "EmailVerificationRequested" -> emailVerificationDeliveryRepository.send(email, token);
            default -> log.debug("Email queue ignored event type={} id={}", eventType, event.get("id"));
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> payload(Map<String, Object> event) {
        var payload = event.get("payload");
        return payload instanceof Map<?, ?> map ? (Map<String, Object>) map : Map.of();
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }
}
