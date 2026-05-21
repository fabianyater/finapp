package com.fyr.finapp.application.usecase.subscription;

import com.fyr.finapp.application.usecase.account.AccountValidator;
import com.fyr.finapp.domain.exception.ForbiddenException;
import com.fyr.finapp.domain.exception.NotFoundException;
import com.fyr.finapp.domain.exception.ValidationException;
import com.fyr.finapp.domain.model.account.Account;
import com.fyr.finapp.domain.model.account.vo.AccountId;
import com.fyr.finapp.domain.model.category.Category;
import com.fyr.finapp.domain.model.category.exception.CategoryErrorCode;
import com.fyr.finapp.domain.model.category.vo.CategoryId;
import com.fyr.finapp.domain.model.user.vo.UserId;
import com.fyr.finapp.domain.shared.vo.TransactionType;
import com.fyr.finapp.domain.spi.category.ICategoryRepository;

final class SubscriptionCommandSupport {
    private SubscriptionCommandSupport() {}

    static Account account(AccountValidator accountValidator, AccountId accountId, UserId userId) {
        var account = accountValidator.getAccountAndValidateAccess(accountId, userId);
        accountValidator.validateAccountNotArchived(account);
        return account;
    }

    static Category expenseCategory(ICategoryRepository categoryRepository, CategoryId categoryId, UserId userId) {
        var category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found", CategoryErrorCode.CATEGORY_NOT_FOUND));
        if (!category.getUserId().equals(userId)) {
            throw new ForbiddenException("Access denied to this category", CategoryErrorCode.ACCESS_DENIED);
        }
        if (category.getType() != TransactionType.EXPENSE) {
            throw new ValidationException("Subscriptions require an expense category", CategoryErrorCode.CATEGORY_TYPE_MISMATCH);
        }
        return category;
    }
}
