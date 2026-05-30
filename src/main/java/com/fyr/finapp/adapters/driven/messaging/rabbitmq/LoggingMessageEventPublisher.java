package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

import com.fyr.finapp.domain.spi.event.IMessageEventPublisher;
import com.fyr.finapp.domain.spi.event.IOutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("worker")
@ConditionalOnMissingBean(IMessageEventPublisher.class)
public class LoggingMessageEventPublisher implements IMessageEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(LoggingMessageEventPublisher.class);

    @Override
    public void publish(IOutboxEventRepository.OutboxEvent event) {
        log.info("RabbitMQ disabled; outbox event id={} type={} aggregate={}:{}",
                event.id(), event.eventType(), event.aggregateType(), event.aggregateId());
    }
}
