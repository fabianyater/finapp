package com.fyr.finapp.adapters.driving.http.dto;

import com.fyr.finapp.domain.api.account.ListAccountsUseCase.AccountResult;
import com.fyr.finapp.domain.shared.pagination.PagedResult;

import java.time.Instant;
import java.util.List;

public record PagedAccountResponse(
        List<AccountDto> data,
        PaginationMeta meta
) {
    public static PagedAccountResponse from(PagedResult<AccountResult> result) {
        return new PagedAccountResponse(
                result.content().stream()
                        .map(AccountDto::from)
                        .toList(),
                new PaginationMeta(
                        result.currentPage(),
                        result.pageSize(),
                        result.totalElements(),
                        result.totalPages(),
                        result.hasNext(),
                        result.hasPrevious()
                )
        );
    }

    public record AccountDto(
            String id,
            String name,
            String type,
            long initialBalance,
            long currentBalance,
            String currency,
            String icon,
            String color,
            boolean isDefault,
            boolean isArchived,
            boolean excludeFromTotal,
            long transactionCount,
            List<MemberDto> members,
            Instant createdAt,
            Instant updatedAt
    ) {
        public static AccountDto from(AccountResult account) {
            return new AccountDto(
                    account.id(),
                    account.name(),
                    account.type(),
                    account.initialBalance(),
                    account.currentBalance(),
                    account.currency(),
                    account.icon(),
                    account.color(),
                    account.isDefault(),
                    account.isArchived(),
                    account.excludeFromTotal(),
                    account.transactionCount(),
                    account.members().stream()
                            .map(MemberDto::from)
                            .toList(),
                    account.createdAt(),
                    account.updatedAt()
            );
        }
    }

    public record MemberDto(
            String userId,
            String email,
            String name,
            Instant joinedAt,
            boolean owner
    ) {
        public static MemberDto from(com.fyr.finapp.domain.api.account.ListAccountsUseCase.AccountMemberResult member) {
            return new MemberDto(
                    member.userId(),
                    member.email(),
                    member.name(),
                    member.joinedAt(),
                    member.owner()
            );
        }
    }
}
