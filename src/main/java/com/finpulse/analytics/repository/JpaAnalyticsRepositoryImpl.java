package com.finpulse.analytics.repository;

import com.finpulse.analytics.dto.ExpenseDistributionDto;
import com.finpulse.analytics.dto.MonthlyFinancialOverviewDto;
import com.finpulse.budget.repository.IBudgetRepository;
import com.finpulse.expense.repository.IExpenseRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * JPA implementation for custom analytics queries.
 */
@Repository
public class JpaAnalyticsRepositoryImpl implements IAnalyticsRepository {

    private final IBudgetRepository budgetRepository;
    private final IExpenseRepository expenseRepository;
    private final EntityManager entityManager;

    @Autowired
    public JpaAnalyticsRepositoryImpl(IBudgetRepository budgetRepository, 
                                     IExpenseRepository expenseRepository,
                                     EntityManager entityManager) {
        this.budgetRepository = budgetRepository;
        this.expenseRepository = expenseRepository;
        this.entityManager = entityManager;
    }

    @Override
    public MonthlyFinancialOverviewDto getMonthlyFinancialOverview(Long userId, Integer month, Integer year) {
        MonthlyFinancialOverviewDto overview = new MonthlyFinancialOverviewDto();

        BigDecimal totalBudget = getTotalAllocatedBudget(userId, month, year);
        BigDecimal totalExpenses = getTotalExpenses(userId, month, year);

        overview.setTotalPlanedBudget(totalBudget);
        overview.setTotalExpenses(totalExpenses);

        BigDecimal remainingBudget = totalBudget.subtract(totalExpenses);
        overview.setRemainingBudget(remainingBudget);

        if (totalBudget.compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal utilizationPercentage = totalExpenses
                    .divide(totalBudget, 2, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            overview.setBudgetUtilizationPercentage(utilizationPercentage);
        } else {
            overview.setBudgetUtilizationPercentage(BigDecimal.ZERO);
        }

        return overview;
    }

    @Override
    public List<ExpenseDistributionDto> getExpenseDistributionByCategory(Long userId,
                                                                         Integer month,
                                                                         Integer year) {

        String sql = """
        SELECT
            c.category_id,
            c.category_name,
            SUM(e.amount) AS total_expense,
            ROUND(
                (
                    SUM(e.amount) /
                    (
                        SELECT COALESCE(SUM(e2.amount), 0)
                        FROM expenses e2
                        WHERE e2.user_id = :userId
                        AND EXTRACT(MONTH FROM e2.expense_date) = :month
                        AND EXTRACT(YEAR FROM e2.expense_date) = :year
                    )
                ) * 100,
                2
            ) AS percentage_contribution
        FROM expenses e
        INNER JOIN categories c
            ON e.category_id = c.category_id
        WHERE e.user_id = :userId
          AND EXTRACT(MONTH FROM e.expense_date) = :month
          AND EXTRACT(YEAR FROM e.expense_date) = :year
        GROUP BY c.category_id, c.category_name
        ORDER BY total_expense DESC
        """;

        Query query = entityManager.createNativeQuery(sql);

        query.setParameter("userId", userId);
        query.setParameter("month", month);
        query.setParameter("year", year);

        List<Object[]> result = query.getResultList();

        return result.stream()
                .map(row -> new ExpenseDistributionDto(
                        ((Number) row[0]).longValue(),
                        (String) row[1],
                        (BigDecimal) row[2],
                        (BigDecimal) row[3]
                ))
                .toList();
    }

    private BigDecimal getTotalAllocatedBudget(Long userId, Integer month, Integer year) {
        return budgetRepository.findByUserIdAndBudgetMonthAndBudgetYear(userId, month, year)
                .stream()
                .map(budget -> budget.getAllocatedAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private BigDecimal getTotalExpenses(Long userId, Integer month, Integer year) {
        return expenseRepository.findByUserId(userId)
                .stream()
                .filter(expense -> expense.getExpenseDate().getYear() == year 
                        && expense.getExpenseDate().getMonthValue() == month)
                .map(expense -> expense.getAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
