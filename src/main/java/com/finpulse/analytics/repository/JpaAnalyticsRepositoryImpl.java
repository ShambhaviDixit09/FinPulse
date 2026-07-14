package com.finpulse.analytics.repository;

import com.finpulse.analytics.dto.BudgetVsActualSpendingDto;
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

    @Override
    public List<BudgetVsActualSpendingDto> getBudgetVsActualSpendingByCategory(Long userId, Integer month, Integer year) {
        Query query = this.entityManager.createNativeQuery("""
SELECT
    c.category_id,
    c.category_name,
    COALESCE(b.total_budget, 0) AS total_budget,
    COALESCE(e.total_expense, 0) AS total_expense,
    COALESCE(b.total_budget, 0) - COALESCE(e.total_expense, 0) AS remaining,
    CASE
        WHEN COALESCE(b.total_budget, 0) = 0 THEN 'NO_BUDGET'
        WHEN COALESCE(e.total_expense, 0) > COALESCE(b.total_budget, 0) THEN 'OVER_BUDGET'
        WHEN COALESCE(e.total_expense, 0) = COALESCE(b.total_budget, 0) THEN 'ON_BUDGET'
        ELSE 'UNDER_BUDGET'
    END AS status
FROM categories c
LEFT JOIN (
    SELECT
        category_id,
        SUM(amount) AS total_expense
    FROM expenses
    WHERE user_id = :userId
      AND (:year IS NULL OR EXTRACT(YEAR FROM expense_date) = :year)
      AND (:month IS NULL OR EXTRACT(MONTH FROM expense_date) = :month)
    GROUP BY category_id
) e
ON c.category_id = e.category_id
LEFT JOIN (
    SELECT
        category_id,
        SUM(allocated_amount) AS total_budget
    FROM budgets
    WHERE user_id = :userId
      AND (:year IS NULL OR budget_year = :year)
      AND (:month IS NULL OR budget_month = :month)
    GROUP BY category_id
) b
ON c.category_id = b.category_id
WHERE e.category_id IS NOT NULL
   OR b.category_id IS NOT NULL
ORDER BY total_expense DESC
""");

        if(month != null && month <= 12 && month >= 1) {
            query.setParameter("month", month);
        } else {
            query.setParameter("month", null);
        }
        if(year != null) {
            query.setParameter("year", year);
        } else {
            query.setParameter("year", null);
        }
        query.setParameter("userId", userId);
        List<Object[]> result = query.getResultList();

        return result.stream()
                .map(row -> new BudgetVsActualSpendingDto(
                        ((Long) row[0]),
                        (String) row[1],
                        (BigDecimal) row[2],
                        (BigDecimal) row[3],
                        (BigDecimal) row[4],
                        (String) row[5]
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
