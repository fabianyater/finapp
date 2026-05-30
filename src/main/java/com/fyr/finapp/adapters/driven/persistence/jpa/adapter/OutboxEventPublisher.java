package com.fyr.finapp.adapters.driven.persistence.jpa.adapter;

import com.fyr.finapp.domain.spi.event.IEventPublisher;
import com.fyr.finapp.domain.spi.event.IOutboxEventRepository;
import lombok.RequiredArgsConstructor;

import java.util.Map;

@RequiredArgsConstructor
public class OutboxEventPublisher implements IEventPublisher {
    private final IOutboxEventRepository outboxEventRepository;

    @Override
    public void publish(String eventType, String aggregateType, String aggregateId, Map<String, Object> payload) {
        outboxEventRepository.save(new IOutboxEventRepository.SaveCommand(
                aggregateType,
                aggregateId,
                eventType,
                payload
        ));
    }
}
