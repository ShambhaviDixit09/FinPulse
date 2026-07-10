package com.finpulse.budget.service;

import com.finpulse.budget.dto.CreateBudgetDto;
import com.finpulse.budget.dto.GetBudgetDto;
import com.finpulse.budget.dto.UpdateBudgetDto;
import com.finpulse.budget.entity.Budget;
import com.finpulse.budget.exception.BudgetNotFoundException;
import com.finpulse.budget.exception.DuplicateBudgetException;
import com.finpulse.budget.exception.InvalidBudgetDataException;
import com.finpulse.budget.repository.IBudgetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service implementation for budget operations.
 */
@Service
public class BudgetServiceImpl implements IBudgetService {

    private final IBudgetRepository budgetRepository;

    @Autowired
    public BudgetServiceImpl(IBudgetRepository budgetRepository) {
        this.budgetRepository = budgetRepository;
    }

    @Override
    public Budget createBudget(Long userId, CreateBudgetDto createBudgetDto) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }

        if (createBudgetDto == null || createBudgetDto.getCategoryId() == null) {
            throw new InvalidBudgetDataException("Category ID is required");
        }

        if (createBudgetDto.getBudgetMonth() == null || createBudgetDto.getBudgetMonth() < 1 || createBudgetDto.getBudgetMonth() > 12) {
            throw new InvalidBudgetDataException("Budget month must be between 1 and 12");
        }

        if (createBudgetDto.getBudgetYear() == null) {
            throw new InvalidBudgetDataException("Budget year is required");
        }

        if (createBudgetDto.getAllocatedAmount() == null || createBudgetDto.getAllocatedAmount().signum() <= 0) {
            throw new InvalidBudgetDataException("Allocated amount must be greater than 0");
        }

        if (budgetRepository.existsByUserIdAndCategoryIdAndBudgetMonthAndBudgetYear(
                userId, createBudgetDto.getCategoryId(), createBudgetDto.getBudgetMonth(), createBudgetDto.getBudgetYear())) {
            throw new DuplicateBudgetException("Budget already exists for this category in the specified month and year");
        }

        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setCategoryId(createBudgetDto.getCategoryId());
        budget.setBudgetMonth(createBudgetDto.getBudgetMonth());
        budget.setBudgetYear(createBudgetDto.getBudgetYear());
        budget.setAllocatedAmount(createBudgetDto.getAllocatedAmount());

        return budgetRepository.save(budget);
    }

    @Override
    public List<GetBudgetDto> getAllBudgetsByUserId(Long userId) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }

        List<Budget> budgets = budgetRepository.findByUserId(userId);

        return budgets.stream()
                .map(this::convertToGetBudgetDto)
                .collect(Collectors.toList());
    }

    @Override
    public GetBudgetDto getBudgetById(Long userId, Long budgetId) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }

        if (budgetId == null) {
            throw new InvalidBudgetDataException("Budget ID is required");
        }

        Optional<Budget> budget = budgetRepository.findByUserIdAndBudgetId(userId, budgetId);

        if (budget.isEmpty()) {
            throw new BudgetNotFoundException("Budget not found for this user");
        }

        return convertToGetBudgetDto(budget.get());
    }

    @Override
    public List<GetBudgetDto> getBudgetsByMonthAndYear(Long userId, Integer budgetMonth, Integer budgetYear) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }

        if (budgetMonth == null || budgetMonth < 1 || budgetMonth > 12) {
            throw new InvalidBudgetDataException("Budget month must be between 1 and 12");
        }

        if (budgetYear == null) {
            throw new InvalidBudgetDataException("Budget year is required");
        }

        List<Budget> budgets = budgetRepository.findByUserIdAndBudgetMonthAndBudgetYear(userId, budgetMonth, budgetYear);

        return budgets.stream()
                .map(this::convertToGetBudgetDto)
                .collect(Collectors.toList());
    }

    @Override
    public List<GetBudgetDto> getBudgetsByMonthOrYear(Long userId, Integer budgetMonth, Integer budgetYear) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }

        if (budgetMonth == null && budgetYear == null) {
            throw new InvalidBudgetDataException("At least one of budget month or budget year is required");
        }

        List<Budget> budgets;

        if (budgetMonth != null && budgetYear != null) {
            if (budgetMonth < 1 || budgetMonth > 12) {
                throw new InvalidBudgetDataException("Budget month must be between 1 and 12");
            }
            budgets = budgetRepository.findByUserIdAndBudgetMonthAndBudgetYear(userId, budgetMonth, budgetYear);
        } else if (budgetMonth != null) {
            if (budgetMonth < 1 || budgetMonth > 12) {
                throw new InvalidBudgetDataException("Budget month must be between 1 and 12");
            }
            budgets = budgetRepository.findByUserIdAndBudgetMonth(userId, budgetMonth);
        } else {
            budgets = budgetRepository.findByUserIdAndBudgetYear(userId, budgetYear);
        }

        return budgets.stream()
                .map(this::convertToGetBudgetDto)
                .collect(Collectors.toList());
    }

    @Override
    public Budget updateBudget(Long userId, Long budgetId, UpdateBudgetDto updateBudgetDto) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }

        if (budgetId == null) {
            throw new InvalidBudgetDataException("Budget ID is required");
        }

        if (updateBudgetDto == null || updateBudgetDto.getAllocatedAmount() == null) {
            throw new InvalidBudgetDataException("Allocated amount is required");
        }

        if (updateBudgetDto.getAllocatedAmount().signum() <= 0) {
            throw new InvalidBudgetDataException("Allocated amount must be greater than 0");
        }

        Optional<Budget> budget = budgetRepository.findByUserIdAndBudgetId(userId, budgetId);

        if (budget.isEmpty()) {
            throw new BudgetNotFoundException("Budget not found for this user");
        }

        Budget existingBudget = budget.get();
        existingBudget.setAllocatedAmount(updateBudgetDto.getAllocatedAmount());

        return budgetRepository.save(existingBudget);
    }

    @Override
    public void deleteBudget(Long userId, Long budgetId) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }

        if (budgetId == null) {
            throw new InvalidBudgetDataException("Budget ID is required");
        }

        Optional<Budget> budget = budgetRepository.findByUserIdAndBudgetId(userId, budgetId);

        if (budget.isEmpty()) {
            throw new BudgetNotFoundException("Budget not found for this user");
        }

        budgetRepository.deleteById(budgetId);
    }

    @Override
    public void deleteAllBudgetsByUserId(Long userId) {
        if (userId == null) {
            throw new InvalidBudgetDataException("User ID is required");
        }

        budgetRepository.deleteByUserId(userId);
    }

    private GetBudgetDto convertToGetBudgetDto(Budget budget) {
        return new GetBudgetDto(
                budget.getBudgetId(),
                budget.getCategoryId(),
                budget.getBudgetMonth(),
                budget.getBudgetYear(),
                budget.getAllocatedAmount(),
                budget.getCreatedAt(),
                budget.getUpdatedAt()
        );
    }
}
