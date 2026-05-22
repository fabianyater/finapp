package com.fyr.finapp.adapters.driving.http.admin;

import com.fyr.finapp.adapters.driven.persistence.jpa.dto.DailyCountView;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.AccountJpaRepository;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.RecurringTransactionJpaRepository;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.SubscriptionJpaRepository;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.TransactionJpaRepository;
import com.fyr.finapp.adapters.driven.persistence.jpa.repository.UserJpaRepository;
import com.fyr.finapp.adapters.driving.http.dto.AdminMetricsResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Collection;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Service
@RequiredArgsConstructor
public class AdminMetricsQueryService {
    private static final int ACTIVITY_DAYS = 14;

    private final UserJpaRepository userJpaRepository;
    private final AccountJpaRepository accountJpaRepository;
    private final TransactionJpaRepository transactionJpaRepository;
    private final RecurringTransactionJpaRepository recurringTransactionJpaRepository;
    private final SubscriptionJpaRepository subscriptionJpaRepository;

    @Transactional(readOnly = true)
    public AdminMetricsResponse get() {
        LocalDate today = LocalDate.now(ZoneOffset.UTC);
        LocalDate firstDay = today.minusDays(ACTIVITY_DAYS - 1L);
        OffsetDateTime from = firstDay.atStartOfDay().atOffset(ZoneOffset.UTC);

        Map<LocalDate, Long> newUsers = toDailyTotals(userJpaRepository.countCreatedByDaySince(from));
        Map<LocalDate, Long> transactions = toDailyTotals(transactionJpaRepository.countCreatedByDaySince(from));

        var totals = new AdminMetricsResponse.Totals(
                userJpaRepository.count(),
                userJpaRepository.countByEmailVerifiedTrue(),
                accountJpaRepository.count(),
                transactionJpaRepository.count(),
                transactionJpaRepository.countDeleted(),
                recurringTransactionJpaRepository.count(),
                recurringTransactionJpaRepository.countByActiveTrue(),
                subscriptionJpaRepository.count(),
                subscriptionJpaRepository.countByStatus("ACTIVE")
        );

        var activity = IntStream.range(0, ACTIVITY_DAYS)
                .mapToObj(firstDay::plusDays)
                .map(day -> new AdminMetricsResponse.ActivityPoint(
                        day,
                        newUsers.getOrDefault(day, 0L),
                        transactions.getOrDefault(day, 0L)
                ))
                .toList();

        return new AdminMetricsResponse(Instant.now(), totals, activity);
    }

    private Map<LocalDate, Long> toDailyTotals(Collection<DailyCountView> rows) {
        return rows.stream()
                .collect(Collectors.toMap(DailyCountView::getDay, DailyCountView::getTotal));
    }
}
