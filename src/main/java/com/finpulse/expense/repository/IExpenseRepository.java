package com.finpulse.expense.repository;

import com.finpulse.expense.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Expense entity.
 */
@Repository
public interface IExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByUserId(Long userId);

    Optional<Expense> findByUserIdAndExpenseId(Long userId, Long expenseId);

    List<Expense> findByUserIdAndCategoryId(Long userId, Long categoryId);

    void deleteByUserId(Long userId);

    /**
     * Returns the count of expenses made by a user in a particular month.
     *
     * @param userId  the ID of the user
     * @param year    the year
     * @param month   the month (1-12)
     * @return the number of expenses in the specified month
     */
    @Query("SELECT COUNT(e) FROM Expense e WHERE e.userId = :userId " +
           "AND YEAR(e.expenseDate) = :year AND MONTH(e.expenseDate) = :month")
    Long countExpensesByUserIdAndMonth(@Param("userId") Long userId,
                                          @Param("year") Integer year,
                                          @Param("month") Integer month);
}
