package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.domain.model.account.vo.AccountId;
import com.fyr.finapp.domain.model.category.vo.CategoryId;
import com.fyr.finapp.domain.model.subscription.Subscription;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.shared.vo.Money;
import com.fyr.finapp.domain.shared.vo.RecurringFrequency;
import com.fyr.finapp.domain.spi.notification.INotificationRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class ProcessSubscriptionRemindersServiceTest {
    @Test
    void shouldSaveReminderNotificationAndMarkSubscription() {
        var subscriptionRepository = mock(ISubscriptionRepository.class);
        var notificationRepository = mock(INotificationRepository.class);
        var subscription = Subscription.create(
                UserId.of(UUID.randomUUID().toString()),
                AccountId.of(UUID.randomUUID().toString()),
                CategoryId.of(UUID.randomUUID().toString()),
                "Cloud storage",
                Money.of(10000L, "COP"),
                RecurringFrequency.MONTHLY,
                LocalDate.now().plusDays(1),
                3,
                true
        );
        when(subscriptionRepository.findReminderCandidates(any())).thenReturn(List.of(subscription));

        new ProcessSubscriptionRemindersService(subscriptionRepository, notificationRepository).process();

        var notification = ArgumentCaptor.forClass(INotificationRepository.SaveCommand.class);
        verify(notificationRepository).save(notification.capture());
        verify(subscriptionRepository).save(subscription);
        assertEquals("SUBSCRIPTION_REMINDER", notification.getValue().type());
        assertEquals(subscription.getNextDueDate(), subscription.getLastReminderForDueDate());
    }
}
