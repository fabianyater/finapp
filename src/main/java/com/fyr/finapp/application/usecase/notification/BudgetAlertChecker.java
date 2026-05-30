package com.fyr.finapp.application.usecase.notification;

import com.fyr.finapp.adapters.driven.persistence.jpa.repository.BudgetJpaRepository;
import com.fyr.finapp.domain.spi.event.IEventPublisher;
import com.fyr.finapp.domain.spi.notification.INotificationRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.UUID;

public class BudgetAlertChecker {
    private static final Logger log = LoggerFactory.getLogger(BudgetAlertChecker.class);

    private final BudgetJpaRepository budgetJpaRepository;
    private final IEventPublisher eventPublisher;

    public BudgetAlertChecker(BudgetJpaRepository budgetJpaRepository,
                              INotificationRepository notificationRepository) {
        this(budgetJpaRepository, notificationRepository,
                (eventType, aggregateType, aggregateId, payload) ->
                        notificationRepository.save(new INotificationRepository.SaveCommand(
                                java.util.UUID.fromString(payload.get("userId").toString()),
                                payload.get("notificationType").toString(),
                                payload.get("title").toString(),
                                payload.get("body").toString(),
                                payload
                        )));
    }

    public BudgetAlertChecker(BudgetJpaRepository budgetJpaRepository,
                              INotificationRepository notificationRepository,
                              IEventPublisher eventPublisher) {
        this.budgetJpaRepository = budgetJpaRepository;
        this.eventPublisher = eventPublisher;
    }

    public void check(UUID userId, UUID categoryId, String categoryName) {
        try {
            var budget = budgetJpaRepository.findByCategoryIdAndUserId(categoryId, userId).orElse(null);
            if (budget == null) return;

            var now = OffsetDateTime.now(ZoneOffset.UTC);
            var periodStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0).withNano(0);
            var periodEnd = periodStart.plusMonths(1);

            var rows = budgetJpaRepository.findAllWithSpent(userId, periodStart, periodEnd);
            var row = rows.stream()
                    .filter(r -> ((UUID) r[0]).equals(budget.getId()))
                    .findFirst().orElse(null);
            if (row == null) return;

            long limit = ((Number) row[2]).longValue();
            long spent = ((Number) row[6]).longValue();
            if (limit <= 0) return;

            double pct = (double) spent / limit * 100;

            if (pct >= 100) {
                publishBudgetEvent(
                        userId,
                        categoryId,
                        categoryName,
                        spent,
                        limit,
                        pct,
                        "Presupuesto superado",
                        categoryName + ": has gastado " + (int) pct + "% del limite mensual"
                );
            } else if (pct >= 80) {
                publishBudgetEvent(
                        userId,
                        categoryId,
                        categoryName,
                        spent,
                        limit,
                        pct,
                        "Alerta de presupuesto",
                        categoryName + " al " + (int) pct + "% del limite mensual"
                );
            }
        } catch (Exception e) {
            log.warn("Failed to check budget alert for userId={} categoryId={}", userId, categoryId, e);
        }
    }

    private void publishBudgetEvent(UUID userId, UUID categoryId, String categoryName, long spent, long limit,
                                    double pct, String title, String body) {
        eventPublisher.publish(
                "BudgetExceeded",
                "Budget",
                categoryId.toString(),
                Map.of(
                        "userId", userId.toString(),
                        "categoryId", categoryId.toString(),
                        "categoryName", categoryName,
                        "notificationType", "BUDGET_ALERT",
                        "title", title,
                        "body", body,
                        "spent", spent,
                        "limit", limit,
                        "percentage", (int) pct
                )
        );
    }
}
