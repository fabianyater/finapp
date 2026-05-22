package com.fyr.finapp.application.usecase.account;

import com.fyr.finapp.domain.api.account.ListAccountsUseCase;
import com.fyr.finapp.domain.model.account.Account;
import com.fyr.finapp.domain.shared.pagination.PagedResult;
import com.fyr.finapp.domain.spi.account.IAccountRepository;
import com.fyr.finapp.domain.spi.auth.IAuthenticationRepository;

public class ListAccountsService implements ListAccountsUseCase {
    private final IAccountRepository accountRepository;
    private final IAuthenticationRepository authenticationRepository;

    public ListAccountsService(IAccountRepository accountRepository, IAuthenticationRepository authenticationRepository) {
        this.accountRepository = accountRepository;
        this.authenticationRepository = authenticationRepository;
    }

    @Override
    public PagedResult<AccountResult> execute(AccountQuery query) {
        var userId = authenticationRepository.getCurrentUserId();
        var filters = mapToFilters(query);
        var pagedAccounts = accountRepository.findByUserId(userId, filters);

        var accountResults = pagedAccounts.accounts().stream()
                .map(account -> mapToResult(account, pagedAccounts))
                .toList();

        return new PagedResult<>(
                accountResults,
                query.pageRequest().page(),
                query.pageRequest().size(),
                pagedAccounts.totalElements(),
                pagedAccounts.totalPages(),
                pagedAccounts.hasNext(),
                pagedAccounts.hasPrevious()
        );
    }

    private IAccountRepository.AccountFilters mapToFilters(AccountQuery query) {
        return new IAccountRepository.AccountFilters(
                query.pageRequest(),
                query.types(),
                query.search(),
                query.createdAfter(),
                query.createdBefore(),
                query.includeSummary()
        );
    }

    private AccountResult mapToResult(Account account, IAccountRepository.PagedAccounts pagedAccounts) {
        var accountId = account.getId().value().toString();
        return new AccountResult(
                accountId,
                account.getName().value(),
                account.getType().name(),
                account.getInitialBalance().amount(),
                account.getCurrentBalance().amount(),
                account.getInitialBalance().currency().code(),
                account.getIcon().name(),
                account.getColor().value(),
                account.isDefaultAccount(),
                account.isArchived(),
                account.isExcludeFromTotal(),
                pagedAccounts.transactionCounts().getOrDefault(accountId, 0L),
                pagedAccounts.members().getOrDefault(accountId, java.util.List.of())
                        .stream()
                        .map(member -> new AccountMemberResult(
                                member.userId(),
                                member.email(),
                                member.name(),
                                member.joinedAt(),
                                member.owner()
                        ))
                        .toList(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
