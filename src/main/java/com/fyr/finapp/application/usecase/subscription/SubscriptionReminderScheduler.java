package com.fyr.finapp.application.usecase.subscription;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("worker")
public class SubscriptionReminderScheduler {
    private final ProcessSubscriptionRemindersService processService;

    public SubscriptionReminderScheduler(ProcessSubscriptionRemindersService processService) {
        this.processService = processService;
    }

    @Scheduled(cron = "0 15 8 * * *", zone = "America/Bogota")
    public void trigger() {
        processService.process();
    }
}
