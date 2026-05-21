package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.domain.spi.notification.INotificationRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;
import jakarta.transaction.Transactional;

import java.time.LocalDate;
import java.util.Map;

public class ProcessSubscriptionRemindersService {
    private final ISubscriptionRepository subscriptionRepository;
    private final INotificationRepository notificationRepository;

    public ProcessSubscriptionRemindersService(
            ISubscriptionRepository subscriptionRepository,
            INotificationRepository notificationRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.notificationRepository = notificationRepository;
    }

    @Transactional
    public void process() {
        var today = LocalDate.now();
        for (var subscription : subscriptionRepository.findReminderCandidates(today)) {
            if (!subscription.shouldRemindOn(today)) {
                continue;
            }
            notificationRepository.save(new INotificationRepository.SaveCommand(
                    subscription.getUserId().value(),
                    "SUBSCRIPTION_REMINDER",
                    "Subscription due soon",
                    subscription.getName() + " is due on " + subscription.getNextDueDate(),
                    Map.of(
                            "subscriptionId", subscription.getId().value().toString(),
                            "dueDate", subscription.getNextDueDate().toString()
                    )
            ));
            subscription.markReminderSent();
            subscriptionRepository.save(subscription);
        }
    }
}
