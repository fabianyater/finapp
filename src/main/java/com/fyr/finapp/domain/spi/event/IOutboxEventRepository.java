package com.fyr.finapp.domain.spi.event;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface IOutboxEventRepository {

    record SaveCommand(
            String aggregateType,
            String aggregateId,
            String eventType,
            Map<String, Object> payload
    ) {}

    record OutboxEvent(
            UUID id,
            String aggregateType,
            String aggregateId,
            String eventType,
            Map<String, Object> payload,
            String status,
            int attempts,
            OffsetDateTime createdAt
    ) {}

    void save(SaveCommand command);

    List<OutboxEvent> findPublishable(int limit, int maxAttempts);

    void markPublished(UUID id);

    void markFailed(UUID id, String error);
}
