package com.fyr.finapp.domain.api.subscription;

public interface CreateSubscriptionUseCase {
    Result create(Command command);

    record Command(
            String name,
            String accountId,
            String categoryId,
            Long amount,
            String frequency,
            String nextDueDate,
            Integer reminderDaysBefore,
            Boolean autoRenew
    ) {}

    record Result(String id) {}
}
