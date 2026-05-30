package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.domain.spi.event.IEventPublisher;
import com.fyr.finapp.domain.spi.notification.INotificationRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.Map;

public class ProcessSubscriptionRemindersService {
    private final ISubscriptionRepository subscriptionRepository;
    private final IEventPublisher eventPublisher;

    public ProcessSubscriptionRemindersService(
            ISubscriptionRepository subscriptionRepository,
            INotificationRepository notificationRepository) {
        this(subscriptionRepository, notificationRepository,
                (eventType, aggregateType, aggregateId, payload) ->
                        notificationRepository.save(new INotificationRepository.SaveCommand(
                                java.util.UUID.fromString(payload.get("userId").toString()),
                                payload.get("notificationType").toString(),
                                payload.get("title").toString(),
                                payload.get("body").toString(),
                                payload
                        )));
    }

    public ProcessSubscriptionRemindersService(
            ISubscriptionRepository subscriptionRepository,
            INotificationRepository notificationRepository,
            IEventPublisher eventPublisher) {
        this.subscriptionRepository = subscriptionRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public void process() {
        var today = LocalDate.now();
        for (var subscription : subscriptionRepository.findReminderCandidates(today)) {
            if (!subscription.shouldRemindOn(today)) {
                continue;
            }
            eventPublisher.publish(
                    "SubscriptionReminderDue",
                    "Subscription",
                    subscription.getId().value().toString(),
                    Map.of(
                            "subscriptionId", subscription.getId().value().toString(),
                            "userId", subscription.getUserId().value().toString(),
                            "name", subscription.getName(),
                            "dueDate", subscription.getNextDueDate().toString(),
                            "notificationType", "SUBSCRIPTION_REMINDER",
                            "title", "Subscription due soon",
                            "body", subscription.getName() + " is due on " + subscription.getNextDueDate()
                    )
            );
            subscription.markReminderSent();
            subscriptionRepository.save(subscription);
        }
    }
}
