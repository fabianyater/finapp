package com.fyr.finapp.domain.model.subscription;

import com.fyr.finapp.domain.model.account.vo.AccountId;
import com.fyr.finapp.domain.model.category.vo.CategoryId;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.shared.vo.Money;
import com.fyr.finapp.domain.shared.vo.RecurringFrequency;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SubscriptionTest {
    @Test
    void shouldAdvancePastPaidDateAfterLatePayment() {
        var subscription = create(LocalDate.of(2026, 4, 15), 3);

        subscription.markPaid(LocalDate.of(2026, 5, 20));

        assertEquals(LocalDate.of(2026, 6, 15), subscription.getNextDueDate());
        assertEquals(LocalDate.of(2026, 5, 20), subscription.getLastPaidDate());
    }

    @Test
    void shouldRemindOnceForCurrentDueDate() {
        var subscription = create(LocalDate.of(2026, 5, 25), 5);

        assertTrue(subscription.shouldRemindOn(LocalDate.of(2026, 5, 21)));

        subscription.markReminderSent();

        assertFalse(subscription.shouldRemindOn(LocalDate.of(2026, 5, 21)));
    }

    private Subscription create(LocalDate nextDueDate, int reminderDaysBefore) {
        return Subscription.create(
                UserId.of(UUID.randomUUID().toString()),
                AccountId.of(UUID.randomUUID().toString()),
                CategoryId.of(UUID.randomUUID().toString()),
                "Streaming",
                Money.of(25900L, "COP"),
                RecurringFrequency.MONTHLY,
                nextDueDate,
                reminderDaysBefore,
                true
        );
    }
}
