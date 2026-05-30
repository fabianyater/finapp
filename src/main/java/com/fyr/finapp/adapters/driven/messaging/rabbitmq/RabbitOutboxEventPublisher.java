package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

import com.fyr.finapp.domain.spi.event.IMessageEventPublisher;
import com.fyr.finapp.domain.spi.event.IOutboxEventRepository;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@Profile("worker")
@ConditionalOnProperty(name = "finapp.events.rabbitmq.enabled", havingValue = "true")
public class RabbitOutboxEventPublisher implements IMessageEventPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final String exchangeName;

    public RabbitOutboxEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Value("${finapp.events.rabbitmq.exchange:" + RabbitMqEventNames.EXCHANGE + "}") String exchangeName) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchangeName = exchangeName;
    }

    @Override
    public void publish(IOutboxEventRepository.OutboxEvent event) {
        rabbitTemplate.convertAndSend(exchangeName, routingKeyFor(event.eventType()), toMessage(event));
    }

    private Map<String, Object> toMessage(IOutboxEventRepository.OutboxEvent event) {
        return Map.of(
                "id", event.id().toString(),
                "eventType", event.eventType(),
                "aggregateType", event.aggregateType(),
                "aggregateId", event.aggregateId(),
                "payload", event.payload(),
                "createdAt", event.createdAt().toString()
        );
    }

    private String routingKeyFor(String eventType) {
        return switch (eventType) {
            case "PasswordResetRequested", "EmailVerificationRequested", "UserRegistered" -> "email." + eventType;
            case "BudgetExceeded", "SubscriptionReminderDue", "AccountMemberInvited" -> "notification." + eventType;
            case "MonthlySummaryRequested" -> "summary." + eventType;
            default -> "notification." + eventType;
        };
    }
}
