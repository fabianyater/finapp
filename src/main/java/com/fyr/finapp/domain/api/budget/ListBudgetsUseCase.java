package com.fyr.finapp.domain.api.budget;

import java.util.List;
import java.time.YearMonth;

public interface ListBudgetsUseCase {
    List<BudgetResult> list(YearMonth month);

    record BudgetResult(
            String id,
            String categoryId,
            String categoryName,
            String categoryColor,
            String categoryIcon,
            long limitAmount,
            long spentAmount
    ) {}
}
