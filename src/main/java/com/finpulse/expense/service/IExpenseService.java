package com.finpulse.expense.service;

import com.finpulse.expense.dto.CreateExpenseDto;
import com.finpulse.expense.entity.Expense;

import java.util.List;

/**
 * Service interface for expense operations.
 */
public interface IExpenseService {
    
    Expense createExpense(Long userId, CreateExpenseDto createExpenseDto);
    
    List<Expense> getAllExpensesByUserId(Long userId);
    
    Expense getExpenseById(Long userId, Long expenseId);
    
    List<Expense> getExpensesByCategoryId(Long userId, Long categoryId);
    
    Expense updateExpense(Long userId, Long expenseId, CreateExpenseDto createExpenseDto);
    
    void deleteExpense(Long userId, Long expenseId);
    
    void deleteAllExpensesByUserId(Long userId);
}
