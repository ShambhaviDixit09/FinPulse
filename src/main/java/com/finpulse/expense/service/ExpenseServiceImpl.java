package com.finpulse.expense.service;

import com.finpulse.expense.dto.CreateExpenseDto;
import com.finpulse.expense.entity.Expense;
import com.finpulse.expense.repository.IExpenseRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

/**
 * Service implementation for expense operations.
 */
@Service
public class ExpenseServiceImpl implements IExpenseService {

    private final IExpenseRepository expenseRepository;

    @Autowired
    public ExpenseServiceImpl(IExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    @Override
    public Expense createExpense(Long userId, CreateExpenseDto createExpenseDto) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (createExpenseDto == null || createExpenseDto.getCategoryId() == null) {
            throw new IllegalArgumentException("Category ID is required");
        }

        if (createExpenseDto.getAmount() == null || createExpenseDto.getAmount().signum() <= 0) {
            throw new IllegalArgumentException("Amount must be greater than 0");
        }

        if (createExpenseDto.getExpenseDate() == null) {
            throw new IllegalArgumentException("Expense date is required");
        }

        Expense expense = new Expense();
        expense.setUserId(userId);
        expense.setCategoryId(createExpenseDto.getCategoryId());
        expense.setAmount(createExpenseDto.getAmount());
        expense.setDescription(createExpenseDto.getDescription());
        expense.setSource(createExpenseDto.getSource() != null ? createExpenseDto.getSource() : "MANUAL");
        expense.setExpenseDate(createExpenseDto.getExpenseDate());

        return expenseRepository.save(expense);
    }

    @Override
    public List<Expense> getAllExpensesByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        return expenseRepository.findByUserId(userId);
    }

    @Override
    public Expense getExpenseById(Long userId, Long expenseId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (expenseId == null) {
            throw new IllegalArgumentException("Expense ID is required");
        }

        Optional<Expense> expense = expenseRepository.findByUserIdAndExpenseId(userId, expenseId);

        if (expense.isEmpty()) {
            throw new RuntimeException("Expense not found for this user");
        }

        return expense.get();
    }

    @Override
    public List<Expense> getExpensesByCategoryId(Long userId, Long categoryId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (categoryId == null) {
            throw new IllegalArgumentException("Category ID is required");
        }

        return expenseRepository.findByUserIdAndCategoryId(userId, categoryId);
    }

    @Override
    public Expense updateExpense(Long userId, Long expenseId, CreateExpenseDto createExpenseDto) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (expenseId == null) {
            throw new IllegalArgumentException("Expense ID is required");
        }

        if (createExpenseDto == null) {
            throw new IllegalArgumentException("Expense data is required");
        }

        Optional<Expense> expense = expenseRepository.findByUserIdAndExpenseId(userId, expenseId);

        if (expense.isEmpty()) {
            throw new RuntimeException("Expense not found for this user");
        }

        Expense existingExpense = expense.get();
        if (createExpenseDto.getCategoryId() != null) {
            existingExpense.setCategoryId(createExpenseDto.getCategoryId());
        }
        if (createExpenseDto.getAmount() != null) {
            existingExpense.setAmount(createExpenseDto.getAmount());
        }
        if (createExpenseDto.getDescription() != null) {
            existingExpense.setDescription(createExpenseDto.getDescription());
        }
        if (createExpenseDto.getSource() != null) {
            existingExpense.setSource(createExpenseDto.getSource());
        }
        if (createExpenseDto.getExpenseDate() != null) {
            existingExpense.setExpenseDate(createExpenseDto.getExpenseDate());
        }

        return expenseRepository.save(existingExpense);
    }

    @Override
    public void deleteExpense(Long userId, Long expenseId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        if (expenseId == null) {
            throw new IllegalArgumentException("Expense ID is required");
        }

        Optional<Expense> expense = expenseRepository.findByUserIdAndExpenseId(userId, expenseId);

        if (expense.isEmpty()) {
            throw new RuntimeException("Expense not found for this user");
        }

        expenseRepository.deleteById(expenseId);
    }

    @Override
    public void deleteAllExpensesByUserId(Long userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID is required");
        }

        expenseRepository.deleteByUserId(userId);
    }
}
