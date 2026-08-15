package com.finpulse.budget.service;

import com.finpulse.budget.entity.Budget;
import com.finpulse.budget.repository.IBudgetRepository;
import com.finpulse.expense.entity.Expense;
import com.finpulse.expense.repository.IExpenseRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Service for calculating budget spending and percentages.
 * Provides methods to determine current spending vs budget limits.
 */
@Service
@Slf4j
public class BudgetSpendingService {

    private final IBudgetRepository budgetRepository;
    private final IExpenseRepository expenseRepository;

    @Autowired
    public BudgetSpendingService(IBudgetRepository budgetRepository, IExpenseRepository expenseRepository) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
    }

    /**
     * Calculates the total spending for a specific budget period.
     *
     * @param userId the user ID
     * @param categoryId the category ID
     * @param month the budget month (1-12)
     * @param year the budget year
     * @return the total amount spent in the period
     */
    public BigDecimal calculateMonthlySpentAmount(Long userId, Long categoryId, Integer month, Integer year) {
        if (userId == null || categoryId == null || month == null || year == null) {
            throw new IllegalArgumentException("User ID, Category ID, month, and year are required");
        }

        List<Expense> expenses = expenseRepository.findByUserIdAndCategoryId(userId, categoryId);
        
        return expenses.stream()
                .filter(expense -> expense.getExpenseDate().getMonthValue() == month &&
                                   expense.getExpenseDate().getYear() == year)
                .map(Expense::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Calculates the budget spending percentage.
     *
     * @param spentAmount the amount spent
     * @param budgetAmount the total budget amount
     * @return the percentage of budget used (0-100+)
     */
    public BigDecimal calculateBudgetPercentage(BigDecimal spentAmount, BigDecimal budgetAmount) {
        if (budgetAmount == null || budgetAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Budget amount must be greater than 0");
        }

        if (spentAmount == null || spentAmount.compareTo(BigDecimal.ZERO) < 0) {
            spentAmount = BigDecimal.ZERO;
        }

        return spentAmount.divide(budgetAmount, 2, RoundingMode.HALF_UP)
                          .multiply(new BigDecimal("100"))
                          .setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Finds the budget for a given expense date.
     *
     * @param userId the user ID
     * @param categoryId the category ID
     * @param expenseDate the expense date
     * @return an Optional containing the budget if found
     */
    public Optional<Budget> getBudgetForExpense(Long userId, Long categoryId, LocalDate expenseDate) {
        if (userId == null || categoryId == null || expenseDate == null) {
            throw new IllegalArgumentException("User ID, Category ID, and expense date are required");
        }

        Integer month = expenseDate.getMonthValue();
        Integer year = expenseDate.getYear();

        return budgetRepository.findByUserIdAndCategoryIdAndBudgetMonthAndBudgetYear(
                userId, categoryId, month, year);
    }

    /**
     * Calculates the current spending percentage for a budget.
     *
     * @param budget the budget entity
     * @return the percentage of budget used
     */
    public BigDecimal calculateBudgetPercentageForBudget(Budget budget) {
        if (budget == null) {
            throw new IllegalArgumentException("Budget is required");
        }

        BigDecimal spent = calculateMonthlySpentAmount(
                budget.getUserId(),
                budget.getCategoryId(),
                budget.getBudgetMonth(),
                budget.getBudgetYear()
        );

        return calculateBudgetPercentage(spent, budget.getAllocatedAmount());
    }
}
