package com.fyr.finapp.adapters.driven.messaging.rabbitmq;

public final class RabbitMqEventNames {
    public static final String EXCHANGE = "finapp.events";

    public static final String EMAIL_QUEUE = "finapp.email.events";
    public static final String NOTIFICATION_QUEUE = "finapp.notification.events";
    public static final String MONTHLY_SUMMARY_QUEUE = "finapp.monthly-summary.events";

    public static final String EMAIL_ROUTING_KEY = "email.#";
    public static final String NOTIFICATION_ROUTING_KEY = "notification.#";
    public static final String MONTHLY_SUMMARY_ROUTING_KEY = "summary.#";

    private RabbitMqEventNames() {
    }
}
