package com.fyr.finapp.domain.api.subscription;

public interface UpdateSubscriptionUseCase {
    void update(Command command);

    record Command(
            String id,
            String name,
            String accountId,
            String categoryId,
            Long amount,
            String frequency,
            String nextDueDate,
            Integer reminderDaysBefore,
            Boolean autoRenew
    ) {}
}
