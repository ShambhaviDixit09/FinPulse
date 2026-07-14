package com.finpulse.analytics.service;

import com.finpulse.analytics.dto.BudgetVsActualSpendingDto;
import com.finpulse.analytics.dto.ExpenseDistributionDto;
import com.finpulse.analytics.dto.MonthlyFinancialOverviewDto;
import com.finpulse.analytics.repository.IAnalyticsRepository;
import com.finpulse.budget.exception.InvalidBudgetDataException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service implementation for analytics operations.
 */
@Service
public class AnalyticsServiceImpl implements IAnalyticsService {

    private final IAnalyticsRepository analyticsRepository;

    @Autowired
    public AnalyticsServiceImpl(IAnalyticsRepository analyticsRepository) {
        this.analyticsRepository = analyticsRepository;
    }

    @Override
    public MonthlyFinancialOverviewDto getMonthlyFinancialOverview(Long userId, Integer month, Integer year) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }
        if (month == null || month < 1 || month > 12) {
            throw new InvalidBudgetDataException("Month must be between 1 and 12");
        }

        if (year == null) {
            throw new InvalidBudgetDataException("Year is required");
        }

        return analyticsRepository.getMonthlyFinancialOverview(userId, month, year);
    }

    @Override
    public List<ExpenseDistributionDto> getExpenseDistributionByCategory(Long userId,
                                                                         Integer month,
                                                                         Integer year) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (month == null) {
            throw new IllegalArgumentException("Month is required");
        }

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        if (year == null) {
            throw new IllegalArgumentException("Year is required");
        }

        if (year < 2000 || year > 2100) {
            throw new IllegalArgumentException("Invalid year");
        }

        return analyticsRepository.getExpenseDistributionByCategory(userId, month, year);
    }

    @Override
    public List<BudgetVsActualSpendingDto> getBudgetVsActualSpendingByCategory(Long userId,
                                                                            Integer month,
                                                                            Integer year) {

        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("Month must be between 1 and 12");
        }

        if (year == null) {
            throw new IllegalArgumentException("Year is required");
        }

        return analyticsRepository.getBudgetVsActualSpendingByCategory(userId, month, year);
    }
}
