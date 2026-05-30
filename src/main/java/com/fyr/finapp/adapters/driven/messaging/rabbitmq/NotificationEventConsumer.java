package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

import com.fyr.finapp.domain.spi.notification.INotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.UUID;

@Component
@Profile("worker")
@ConditionalOnProperty(name = "finapp.events.rabbitmq.enabled", havingValue = "true")
public class NotificationEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(NotificationEventConsumer.class);

    private final INotificationRepository notificationRepository;

    public NotificationEventConsumer(INotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    @RabbitListener(queues = RabbitMqEventNames.NOTIFICATION_QUEUE)
    public void handleNotificationEvent(Map<String, Object> event) {
        var payload = payload(event);
        var userId = uuidValue(payload.get("userId"));
        var type = stringValue(payload.get("notificationType"));
        var title = stringValue(payload.get("title"));
        var body = stringValue(payload.get("body"));

        if (userId == null || type.isBlank() || title.isBlank()) {
            log.warn("Skipping notification event with missing fields. type={} id={}",
                    event.get("eventType"), event.get("id"));
            return;
        }

        notificationRepository.save(new INotificationRepository.SaveCommand(
                userId,
                type,
                title,
                body,
                metadata(event, payload)
        ));
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> payload(Map<String, Object> event) {
        var payload = event.get("payload");
        return payload instanceof Map<?, ?> map ? (Map<String, Object>) map : Map.of();
    }

    private Map<String, Object> metadata(Map<String, Object> event, Map<String, Object> payload) {
        return Map.of(
                "eventId", stringValue(event.get("id")),
                "eventType", stringValue(event.get("eventType")),
                "aggregateType", stringValue(event.get("aggregateType")),
                "aggregateId", stringValue(event.get("aggregateId")),
                "payload", payload
        );
    }

    private UUID uuidValue(Object value) {
        if (value == null) return null;
        try {
            return UUID.fromString(value.toString());
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private String stringValue(Object value) {
        return value == null ? "" : value.toString();
    }
}
