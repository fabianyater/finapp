package com.fyr.finapp.application.usecase.recurring;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("worker")
public class RecurringTransactionScheduler {
    private final ProcessRecurringTransactionsService processService;

    public RecurringTransactionScheduler(ProcessRecurringTransactionsService processService) {
        this.processService = processService;
    }

    @Scheduled(cron = "0 10 18 * * *", zone = "America/Bogota")
    public void trigger() {
        processService.process();
    }
}
