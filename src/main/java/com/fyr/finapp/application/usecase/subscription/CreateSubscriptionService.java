package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.application.usecase.account.AccountValidator;
import com.fyr.finapp.domain.api.subscription.CreateSubscriptionUseCase;
import com.fyr.finapp.domain.model.account.vo.AccountId;
import com.fyr.finapp.domain.model.category.vo.CategoryId;
import com.fyr.finapp.domain.model.subscription.Subscription;
import com.fyr.finapp.domain.shared.vo.Money;
import com.fyr.finapp.domain.shared.vo.RecurringFrequency;
import com.fyr.finapp.domain.spi.auth.IAuthenticationRepository;
import com.fyr.finapp.domain.spi.category.ICategoryRepository;
import com.fyr.finapp.domain.spi.subscription.ISubscriptionRepository;
import jakarta.transaction.Transactional;

import java.time.LocalDate;

public class CreateSubscriptionService implements CreateSubscriptionUseCase {
    private final IAuthenticationRepository authenticationRepository;
    private final ISubscriptionRepository subscriptionRepository;
    private final ICategoryRepository categoryRepository;
    private final AccountValidator accountValidator;

    public CreateSubscriptionService(
            IAuthenticationRepository authenticationRepository,
            ISubscriptionRepository subscriptionRepository,
            ICategoryRepository categoryRepository,
            AccountValidator accountValidator) {
        this.authenticationRepository = authenticationRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.categoryRepository = categoryRepository;
        this.accountValidator = accountValidator;
    }

    @Override
    @Transactional
    public Result create(Command command) {
        var userId = authenticationRepository.getCurrentUserId();
        var accountId = AccountId.of(command.accountId());
        var categoryId = CategoryId.of(command.categoryId());
        var account = SubscriptionCommandSupport.account(accountValidator, accountId, userId);
        SubscriptionCommandSupport.expenseCategory(categoryRepository, categoryId, userId);

        var subscription = Subscription.create(
                userId,
                accountId,
                categoryId,
                command.name(),
                Money.of(command.amount(), account.getCurrency().code()),
                RecurringFrequency.fromString(command.frequency()),
                LocalDate.parse(command.nextDueDate()),
                command.reminderDaysBefore() != null ? command.reminderDaysBefore() : 3,
                command.autoRenew() == null || command.autoRenew()
        );

        subscriptionRepository.save(subscription);
        return new Result(subscription.getId().value().toString());
    }
}
