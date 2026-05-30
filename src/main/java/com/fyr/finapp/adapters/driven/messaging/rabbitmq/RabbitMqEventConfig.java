package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("worker")
@ConditionalOnProperty(name = "finapp.events.rabbitmq.enabled", havingValue = "true")
public class RabbitMqEventConfig {

    @Bean
    public TopicExchange finappEventsExchange(
            @Value("${finapp.events.rabbitmq.exchange:" + RabbitMqEventNames.EXCHANGE + "}") String exchangeName) {
        return new TopicExchange(exchangeName, true, false);
    }

    @Bean
    public Queue emailEventsQueue() {
        return new Queue(RabbitMqEventNames.EMAIL_QUEUE, true);
    }

    @Bean
    public Queue notificationEventsQueue() {
        return new Queue(RabbitMqEventNames.NOTIFICATION_QUEUE, true);
    }

    @Bean
    public Queue monthlySummaryEventsQueue() {
        return new Queue(RabbitMqEventNames.MONTHLY_SUMMARY_QUEUE, true);
    }

    @Bean
    public Binding emailEventsBinding(Queue emailEventsQueue, TopicExchange finappEventsExchange) {
        return BindingBuilder.bind(emailEventsQueue)
                .to(finappEventsExchange)
                .with(RabbitMqEventNames.EMAIL_ROUTING_KEY);
    }

    @Bean
    public Binding notificationEventsBinding(Queue notificationEventsQueue, TopicExchange finappEventsExchange) {
        return BindingBuilder.bind(notificationEventsQueue)
                .to(finappEventsExchange)
                .with(RabbitMqEventNames.NOTIFICATION_ROUTING_KEY);
    }

    @Bean
    public Binding monthlySummaryEventsBinding(Queue monthlySummaryEventsQueue, TopicExchange finappEventsExchange) {
        return BindingBuilder.bind(monthlySummaryEventsQueue)
                .to(finappEventsExchange)
                .with(RabbitMqEventNames.MONTHLY_SUMMARY_ROUTING_KEY);
    }

    @Bean
    public JacksonJsonMessageConverter rabbitJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory, JacksonJsonMessageConverter converter) {
        var template = new RabbitTemplate(connectionFactory);
        template.setMessageConverter(converter);
        return template;
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory,
            JacksonJsonMessageConverter converter) {
        var factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(converter);
        return factory;
    }
}
