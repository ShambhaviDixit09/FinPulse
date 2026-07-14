package com.finpulse.analytics.controller;

import com.finpulse.analytics.dto.BudgetVsActualSpendingDto;
import com.finpulse.analytics.dto.ExpenseDistributionDto;
import com.finpulse.analytics.dto.MonthlyFinancialOverviewDto;
import com.finpulse.analytics.service.IAnalyticsService;
import com.finpulse.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for analytics endpoints.
 * Exposes analytics and financial overview APIs.
 */
@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final IAnalyticsService analyticsService;
    private final JwtUtil jwtUtil;

    @Autowired
    public AnalyticsController(IAnalyticsService analyticsService, JwtUtil jwtUtil) {
        this.analyticsService = analyticsService;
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
     * Get monthly financial overview for the authenticated user.
     * Returns total planned budget, total expenses, remaining budget,
     * and budget utilization percentage for the specified month and year.
     *
     * @param month the month (1-12)
     * @param year the year
     * @param authorizationHeader the JWT token from Authorization header
     * @return ResponseEntity with monthly financial overview on success
     */
    @GetMapping("/monthly-overview")
    public ResponseEntity<?> getMonthlyFinancialOverview(
            @RequestParam(value = "month") Integer month,
            @RequestParam(value = "year") Integer year,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        MonthlyFinancialOverviewDto overview = analyticsService.getMonthlyFinancialOverview(userId, month, year);
        return ResponseEntity.status(HttpStatus.OK).body(overview);
    }

    @GetMapping("/expense-distribution")
    public ResponseEntity<?> getExpenseDistributionByCategory(
            @RequestParam(value = "month") Integer month,
            @RequestParam(value = "year") Integer year,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<ExpenseDistributionDto> overview = analyticsService.getExpenseDistributionByCategory(userId, month, year);
        return ResponseEntity.status(HttpStatus.OK).body(overview);
    }

    @GetMapping("/budget-vs-actual-spending")
    public ResponseEntity<?> getBudgetVsActualSpendingByCategory(
            @RequestParam(value = "month") Integer month,
            @RequestParam(value = "year") Integer year,
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        Long userId = extractUserIdFromToken(authorizationHeader);
        List<BudgetVsActualSpendingDto> overview = analyticsService.getBudgetVsActualSpendingByCategory(userId, month, year);
        return ResponseEntity.status(HttpStatus.OK).body(overview);
    }
}
