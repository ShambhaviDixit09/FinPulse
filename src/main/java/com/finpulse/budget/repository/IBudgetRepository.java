package com.finpulse.budget.repository;

import com.finpulse.budget.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Budget entity.
 */
@Repository
public interface IBudgetRepository extends JpaRepository<Budget, Long> {
    
    List<Budget> findByUserId(Long userId);
    
    Optional<Budget> findByUserIdAndBudgetId(Long userId, Long budgetId);
    
    Optional<Budget> findByUserIdAndCategoryIdAndBudgetMonthAndBudgetYear(
            Long userId, Long categoryId, Integer budgetMonth, Integer budgetYear);
    
    boolean existsByUserIdAndCategoryIdAndBudgetMonthAndBudgetYear(
            Long userId, Long categoryId, Integer budgetMonth, Integer budgetYear);
    
    List<Budget> findByUserIdAndBudgetMonthAndBudgetYear(Long userId, Integer budgetMonth, Integer budgetYear);
    
    List<Budget> findByUserIdAndBudgetMonth(Long userId, Integer budgetMonth);
    
    List<Budget> findByUserIdAndBudgetYear(Long userId, Integer budgetYear);
    
    void deleteByUserId(Long userId);
}
