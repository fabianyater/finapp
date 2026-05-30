package com.fyr.finapp.domain.spi.event;

public interface IMessageEventPublisher {
    void publish(IOutboxEventRepository.OutboxEvent event);
}
