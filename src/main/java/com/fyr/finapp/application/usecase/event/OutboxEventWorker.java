package com.fyr.finapp.application.usecase.event;

import com.fyr.finapp.domain.spi.event.IMessageEventPublisher;
import com.fyr.finapp.domain.spi.event.IOutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@Profile("worker")
@ConditionalOnProperty(name = "finapp.events.outbox.enabled", havingValue = "true")
public class OutboxEventWorker {
    private static final Logger log = LoggerFactory.getLogger(OutboxEventWorker.class);

    private final IOutboxEventRepository outboxEventRepository;
    private final IMessageEventPublisher messageEventPublisher;
    private final int batchSize;
    private final int maxAttempts;

    public OutboxEventWorker(
            IOutboxEventRepository outboxEventRepository,
            IMessageEventPublisher messageEventPublisher,
            @Value("${finapp.events.outbox.batch-size:25}") int batchSize,
            @Value("${finapp.events.outbox.max-attempts:5}") int maxAttempts) {
        this.outboxEventRepository = outboxEventRepository;
        this.messageEventPublisher = messageEventPublisher;
        this.batchSize = batchSize;
        this.maxAttempts = maxAttempts;
    }

    @Scheduled(fixedDelayString = "${finapp.events.outbox.fixed-delay-ms:5000}")
    public void publishPendingEvents() {
        var events = outboxEventRepository.findPublishable(batchSize, maxAttempts);

        if (events.isEmpty()) {
            return;
        }

        log.info("Publishing {} outbox event(s)", events.size());

        for (var event : events) {
            try {
                messageEventPublisher.publish(event);
                outboxEventRepository.markPublished(event.id());
            } catch (Exception ex) {
                log.warn("Failed to publish outbox event id={} type={}", event.id(), event.eventType(), ex);
                outboxEventRepository.markFailed(event.id(), ex.getMessage());
            }
        }
    }
}
