package com.fyr.finapp.adapters.driven.persistence.jpa.adapter;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fyr.finapp.adapters.driven.persistence.jpa.entity.OutboxEventEntity;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.OutboxEventJpaRepository;
import com.fyr.finapp.domain.spi.event.IOutboxEventRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RequiredArgsConstructor
public class OutboxEventAdapter implements IOutboxEventRepository {
    private static final Logger log = LoggerFactory.getLogger(OutboxEventAdapter.class);
    private static final int MAX_ERROR_LENGTH = 4000;

    private final OutboxEventJpaRepository jpaRepository;
    private final ObjectMapper objectMapper;

    @Override
    public void save(SaveCommand command) {
        var entity = new OutboxEventEntity();
        entity.setAggregateType(command.aggregateType());
        entity.setAggregateId(command.aggregateId());
        entity.setEventType(command.eventType());
        entity.setPayload(toJson(command.payload()));
        entity.setStatus("PENDING");
        jpaRepository.save(entity);
    }

    @Override
    public List<OutboxEvent> findPublishable(int limit, int maxAttempts) {
        return jpaRepository.findPublishable(limit, maxAttempts).stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    @Transactional
    public void markPublished(UUID id) {
        jpaRepository.markPublished(id, OffsetDateTime.now());
    }

    @Override
    @Transactional
    public void markFailed(UUID id, String error) {
        jpaRepository.markFailed(id, trim(error));
    }

    private OutboxEvent toDomain(OutboxEventEntity entity) {
        return new OutboxEvent(
                entity.getId(),
                entity.getAggregateType(),
                entity.getAggregateId(),
                entity.getEventType(),
                fromJson(entity.getPayload()),
                entity.getStatus(),
                entity.getAttempts(),
                entity.getCreatedAt()
        );
    }

    private String toJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload == null ? Map.of() : payload);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to serialize outbox event payload", ex);
            return "{}";
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fromJson(String json) {
        if (json == null || json.isBlank()) return Collections.emptyMap();
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (JsonProcessingException ex) {
            log.warn("Failed to deserialize outbox event payload", ex);
            return Collections.emptyMap();
        }
    }

    private String trim(String error) {
        if (error == null) return null;
        return error.length() <= MAX_ERROR_LENGTH ? error : error.substring(0, MAX_ERROR_LENGTH);
    }
}
