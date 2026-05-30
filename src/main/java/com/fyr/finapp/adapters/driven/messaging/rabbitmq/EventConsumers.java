package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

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
public class EventConsumers {
    private static final Logger log = LoggerFactory.getLogger(EventConsumers.class);

    @RabbitListener(queues = RabbitMqEventNames.EMAIL_QUEUE)
    public void handleEmailEvent(Map<String, Object> event) {
        log.info("Email event received type={} id={}", event.get("eventType"), event.get("id"));
    }

    @RabbitListener(queues = RabbitMqEventNames.NOTIFICATION_QUEUE)
    public void handleNotificationEvent(Map<String, Object> event) {
        log.info("Notification event received type={} id={}", event.get("eventType"), event.get("id"));
    }

    @RabbitListener(queues = RabbitMqEventNames.MONTHLY_SUMMARY_QUEUE)
    public void handleMonthlySummaryEvent(Map<String, Object> event) {
        log.info("Monthly summary event received type={} id={}", event.get("eventType"), event.get("id"));
    }
}
