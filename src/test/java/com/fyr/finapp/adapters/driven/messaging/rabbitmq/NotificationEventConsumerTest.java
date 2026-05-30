package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

import com.fyr.finapp.domain.spi.notification.INotificationRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationEventConsumerTest {

    private final INotificationRepository notificationRepository = mock(INotificationRepository.class);
    private final NotificationEventConsumer consumer = new NotificationEventConsumer(notificationRepository);

    @Test
    void shouldPersistNotificationFromEventPayload() {
        var userId = UUID.randomUUID();

        consumer.handleNotificationEvent(Map.of(
                "id", "evt-1",
                "eventType", "BudgetExceeded",
                "aggregateType", "Budget",
                "aggregateId", "category-1",
                "payload", Map.of(
                        "userId", userId.toString(),
                        "notificationType", "BUDGET_ALERT",
                        "title", "Alerta de presupuesto",
                        "body", "Comida al 90% del limite"
                )
        ));

        var command = ArgumentCaptor.forClass(INotificationRepository.SaveCommand.class);
        verify(notificationRepository).save(command.capture());
        assertEquals(userId, command.getValue().userId());
        assertEquals("BUDGET_ALERT", command.getValue().type());
        assertEquals("Alerta de presupuesto", command.getValue().title());
    }
}
