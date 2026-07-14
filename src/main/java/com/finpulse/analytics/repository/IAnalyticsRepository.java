package com.finpulse.analytics.repository;

import com.finpulse.analytics.dto.BudgetVsActualSpendingDto;
import com.finpulse.analytics.dto.ExpenseDistributionDto;
import com.finpulse.analytics.dto.MonthlyFinancialOverviewDto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Custom repository interface for analytics queries.
 */
public interface IAnalyticsRepository {
    MonthlyFinancialOverviewDto getMonthlyFinancialOverview(Long userId, Integer month, Integer year);

    List<ExpenseDistributionDto> getExpenseDistributionByCategory(Long userId, Integer month, Integer year);

    List<BudgetVsActualSpendingDto> getBudgetVsActualSpendingByCategory(Long userId, Integer month, Integer year);
}
