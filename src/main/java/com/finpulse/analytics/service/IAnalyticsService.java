package com.finpulse.analytics.service;

import com.finpulse.analytics.dto.BudgetVsActualSpendingDto;
import com.finpulse.analytics.dto.ExpenseDistributionDto;
import com.finpulse.analytics.dto.MonthlyFinancialOverviewDto;

import java.util.List;

public interface IAnalyticsService{
    MonthlyFinancialOverviewDto getMonthlyFinancialOverview(Long userId, Integer month, Integer year);

    List<ExpenseDistributionDto> getExpenseDistributionByCategory(Long userId, Integer month, Integer year);

    List<BudgetVsActualSpendingDto> getBudgetVsActualSpendingByCategory(Long userId, Integer month, Integer year);

}
