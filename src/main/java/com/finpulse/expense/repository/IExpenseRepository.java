package com.finpulse.expense.repository;

import com.finpulse.expense.entity.Expense;
import org.springframework.data.jpa.repository.JpaRepository;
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
}
