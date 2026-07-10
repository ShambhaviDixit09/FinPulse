package com.finpulse.budget.service;

import com.finpulse.budget.dto.CreateBudgetDto;
import com.finpulse.budget.dto.GetBudgetDto;
import com.finpulse.budget.dto.UpdateBudgetDto;
import com.finpulse.budget.entity.Budget;

import java.util.List;

/**
 * Service interface for budget operations.
 */
public interface IBudgetService {
    
    Budget createBudget(Long userId, CreateBudgetDto createBudgetDto);
    
    List<GetBudgetDto> getAllBudgetsByUserId(Long userId);
    
    GetBudgetDto getBudgetById(Long userId, Long budgetId);
    
    List<GetBudgetDto> getBudgetsByMonthAndYear(Long userId, Integer budgetMonth, Integer budgetYear);
    
    List<GetBudgetDto> getBudgetsByMonthOrYear(Long userId, Integer budgetMonth, Integer budgetYear);
    
    Budget updateBudget(Long userId, Long budgetId, UpdateBudgetDto updateBudgetDto);
    
    void deleteBudget(Long userId, Long budgetId);
    
    void deleteAllBudgetsByUserId(Long userId);
}
