package com.fyr.finapp.domain.spi.event;

import java.util.Map;

public interface IEventPublisher {

    void publish(String eventType, String aggregateType, String aggregateId, Map<String, Object> payload);

    static IEventPublisher noop() {
        return (eventType, aggregateType, aggregateId, payload) -> {
        };
    }
}
