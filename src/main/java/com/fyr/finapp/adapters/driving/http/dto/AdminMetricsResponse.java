package com.fyr.finapp.adapters.driving.http.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record AdminMetricsResponse(
        Instant generatedAt,
        Totals totals,
        List<ActivityPoint> activity
) {
    public record Totals(
            long users,
            long verifiedUsers,
            long accounts,
            long activeTransactions,
            long deletedTransactions,
            long recurringTransactions,
            long activeRecurringTransactions,
            long subscriptions,
            long activeSubscriptions
    ) {
    }

    public record ActivityPoint(
            LocalDate day,
            long newUsers,
            long transactions
    ) {
    }
}
