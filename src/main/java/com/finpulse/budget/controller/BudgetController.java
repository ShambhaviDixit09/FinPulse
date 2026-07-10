package com.finpulse.budget.controller;

import com.finpulse.budget.dto.CreateBudgetDto;
import com.finpulse.budget.dto.GetBudgetDto;
import com.finpulse.budget.dto.UpdateBudgetDto;
import com.finpulse.budget.entity.Budget;
import com.finpulse.budget.service.IBudgetService;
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
 * REST Controller for budget endpoints.
 * Exposes budget creation, retrieval, update, and deletion APIs.
 */
@RestController
@RequestMapping("/api/budgets")
public class BudgetController {

    private final IBudgetService budgetService;
    private final JwtUtil jwtUtil;

    @Autowired
    public BudgetController(IBudgetService budgetService, JwtUtil jwtUtil) {
        this.budgetService = budgetService;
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
     * Create a new budget for the authenticated user.
     *
     * @param createBudgetDto the budget data
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with created budget on success
     */
    @PostMapping("/createNewBudget")
    public ResponseEntity<?> createBudget(
            @Valid @RequestBody CreateBudgetDto createBudgetDto,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Budget createdBudget = budgetService.createBudget(userId, createBudgetDto);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdBudget);
    }

    /**
     * Get all budgets for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with list of budget DTOs on success
     */
    @GetMapping("/getAllBudgets")
    public ResponseEntity<?> getAllBudgets(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<GetBudgetDto> budgets = budgetService.getAllBudgetsByUserId(userId);
        return ResponseEntity.status(HttpStatus.OK).body(budgets);
    }

    /**
     * Get a specific budget by ID for the authenticated user.
     *
     * @param budgetId the budget ID
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with budget DTO on success
     */
    @GetMapping("/getById/{budgetId}")
    public ResponseEntity<?> getBudgetById(
            @PathVariable Long budgetId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        GetBudgetDto budget = budgetService.getBudgetById(userId, budgetId);
        return ResponseEntity.status(HttpStatus.OK).body(budget);
    }

    /**
     * Get budgets for a specific month and year for the authenticated user.
     *
     * @param budgetMonth the budget month (1-12)
     * @param budgetYear the budget year
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with list of budget DTOs on success
     */
    @GetMapping("/month/{budgetMonth}/year/{budgetYear}")
    public ResponseEntity<?> getBudgetsByMonthAndYear(
            @PathVariable Integer budgetMonth,
            @PathVariable Integer budgetYear,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<GetBudgetDto> budgets = budgetService.getBudgetsByMonthAndYear(userId, budgetMonth, budgetYear);
        return ResponseEntity.status(HttpStatus.OK).body(budgets);
    }

    /**
     * Get budgets filtered by month and/or year for the authenticated user.
     * At least one of month or year must be provided.
     *
     * @param budgetMonth optional budget month (1-12)
     * @param budgetYear optional budget year
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with list of budget DTOs on success
     */
    @GetMapping("/filter")
    public ResponseEntity<?> getBudgetsByMonthOrYear(
            @RequestParam(value = "month", required = false) Integer budgetMonth,
            @RequestParam(value = "year", required = false) Integer budgetYear,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<GetBudgetDto> budgets = budgetService.getBudgetsByMonthOrYear(userId, budgetMonth, budgetYear);
        return ResponseEntity.status(HttpStatus.OK).body(budgets);
    }

    /**
     * Update an existing budget for the authenticated user.
     *
     * @param budgetId the budget ID to update
     * @param updateBudgetDto the updated budget data
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with updated budget on success
     */
    @PutMapping("/{budgetId}")
    public ResponseEntity<?> updateBudget(
            @PathVariable Long budgetId,
            @Valid @RequestBody UpdateBudgetDto updateBudgetDto,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        Budget updatedBudget = budgetService.updateBudget(userId, budgetId, updateBudgetDto);
        return ResponseEntity.status(HttpStatus.OK).body(updatedBudget);
    }

    /**
     * Delete a budget for the authenticated user.
     *
     * @param budgetId the budget ID to delete
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message on deletion
     */
    @DeleteMapping("/{budgetId}")
    public ResponseEntity<?> deleteBudget(
            @PathVariable Long budgetId,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        budgetService.deleteBudget(userId, budgetId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "Budget deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }

    /**
     * Delete all budgets for the authenticated user.
     *
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with success message on deletion
     */
    @DeleteMapping
    public ResponseEntity<?> deleteAllBudgets(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        budgetService.deleteAllBudgetsByUserId(userId);
        
        Map<String, String> response = new HashMap<>();
        response.put("message", "All budgets deleted successfully");
        return ResponseEntity.status(HttpStatus.OK).body(response);
    }
}
