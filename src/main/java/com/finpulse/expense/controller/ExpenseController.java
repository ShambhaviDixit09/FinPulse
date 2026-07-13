package com.finpulse.expense.controller;

import com.finpulse.expense.dto.CreateExpenseDto;
import com.finpulse.expense.dto.UpdateExpenseDto;
import com.finpulse.expense.entity.Expense;
import com.finpulse.expense.service.IExpenseService;
import com.finpulse.security.JwtUtil;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for expense endpoints.
 * Exposes expense creation, retrieval, update, and deletion APIs.
 */
@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {

    private final IExpenseService expenseService;
    private final JwtUtil jwtUtil;

    @Autowired
    public ExpenseController(IExpenseService expenseService, JwtUtil jwtUtil) {
        this.expenseService = expenseService;
        this.jwtUtil = jwtUtil;
    }

    private Long extractUserIdFromToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization token is required");
        }
        String token = authorizationHeader.substring(7);
        return jwtUtil.getUserIdFromToken(token);
    }

    /**
     * Create a new expense for the authenticated user.
     *
     * @param createExpenseDto the expense data
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with created expense on success
     */
    @PostMapping("/createNewExpense")
    public ResponseEntity<?> createExpense(
            @Valid @RequestBody CreateExpenseDto createExpenseDto,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Expense createdExpense = expenseService.createExpense(userId, createExpenseDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdExpense);
    }

    /**
     * Get all expenses for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with list of expenses on success
     */
    @GetMapping("/getAllExpenses")
    public ResponseEntity<?> getAllExpenses(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<Expense> expenses = expenseService.getAllExpensesByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(expenses);
    }

    /**
     * Get a specific expense by ID for the authenticated user.
     *
     * @param expenseId the expense ID
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with expense on success
     */
    @GetMapping("/{expenseId}")
    public ResponseEntity<?> getExpenseById(
            @PathVariable Long expenseId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Expense expense = expenseService.getExpenseById(userId, expenseId);
        return ResponseEntity.status(HttpStatus.OK).body(expense);
    }

    /**
     * Get all expenses for a specific category for the authenticated user.
     *
     * @param categoryId the category ID
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with list of expenses on success
     */
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<?> getExpensesByCategory(
            @PathVariable Long categoryId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<Expense> expenses = expenseService.getExpensesByCategoryId(userId, categoryId);
        return ResponseEntity.status(HttpStatus.OK).body(expenses);
    }

    /**
     * Update an existing expense for the authenticated user.
     *
     * @param expenseId the expense ID to update
     * @param updateExpenseDto the updated expense data
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with updated expense on success
     */
    @PutMapping("/{expenseId}")
    public ResponseEntity<?> updateExpense(
            @PathVariable Long expenseId,
            @Valid @RequestBody UpdateExpenseDto updateExpenseDto,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Expense updatedExpense = expenseService.updateExpense(userId, expenseId, 
                new CreateExpenseDto(
                        updateExpenseDto.getCategoryId(),
                        updateExpenseDto.getAmount(),
                        updateExpenseDto.getDescription(),
                        updateExpenseDto.getSource(),
                        updateExpenseDto.getExpenseDate()
                ));
        return ResponseEntity.status(HttpStatus.OK).body(updatedExpense);
    }

    /**
     * Delete an expense for the authenticated user.
     *
     * @param expenseId the expense ID to delete
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message on deletion
     */
    @DeleteMapping("/{expenseId}")
    public ResponseEntity<?> deleteExpense(
            @PathVariable Long expenseId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        expenseService.deleteExpense(userId, expenseId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Expense deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Delete all expenses for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message on deletion
     */
    @DeleteMapping
    public ResponseEntity<?> deleteAllExpenses(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        expenseService.deleteAllExpensesByUserId(userId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "All expenses deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
