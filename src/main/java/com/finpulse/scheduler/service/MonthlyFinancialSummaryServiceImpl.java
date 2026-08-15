package com.finpulse.scheduler.service;

import com.finpulse.analytics.dto.MonthlyFinancialOverviewDto;
import com.finpulse.analytics.service.IAnalyticsService;
import com.finpulse.expense.repository.IExpenseRepository;
import com.finpulse.scheduler.dto.MonthlyFinancialSummaryDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.time.format.DateTimeFormatter;

/**
 * Service implementation for generating monthly financial summaries.
 */
@Service
public class MonthlyFinancialSummaryServiceImpl implements IMonthlyFinancialSummaryService {

    private final IAnalyticsService analyticsService;
    private final IExpenseRepository expenseRepository;

    @Autowired
    public MonthlyFinancialSummaryServiceImpl(IAnalyticsService analyticsService,
                                              IExpenseRepository expenseRepository) {
        this.analyticsService = analyticsService;
        this.expenseRepository = expenseRepository;
    }

    @Override
    public MonthlyFinancialSummaryDto getMonthlyFinancialSummary(Long userId, Integer month, Integer year) {
        MonthlyFinancialOverviewDto overview = analyticsService.getMonthlyFinancialOverview(userId, month, year);

        Long transactionCount = expenseRepository.countExpensesByUserIdAndMonth(userId, year, month);

        String monthString = YearMonth.of(year, month).format(DateTimeFormatter.ofPattern("MMMM yyyy"));

        MonthlyFinancialSummaryDto summary = new MonthlyFinancialSummaryDto();
        summary.setUserId(userId);
        summary.setMonth(monthString);
        summary.setTotalExpenses(overview.getTotalExpenses());
        summary.setTotalBudget(overview.getTotalPlanedBudget());
        summary.setRemainingBudget(overview.getRemainingBudget());
        summary.setBudgetUtilizationPercentage(overview.getBudgetUtilizationPercentage());
        summary.setTotalTransactions(transactionCount);

        return summary;
    }
}
