package com.finpulse.scheduler.controller;

import com.finpulse.scheduler.dto.MonthlyFinancialSummaryDto;
import com.finpulse.scheduler.service.EmailServiceImpl;
import com.finpulse.scheduler.service.MonthlyFinancialSummaryServiceImpl;
import com.finpulse.security.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller for scheduler operations including monthly financial summary notifications.
 */
@RestController
@RequestMapping("/api/scheduler")
public class SchedulerController {

    private final MonthlyFinancialSummaryServiceImpl financialSummaryService;
    private final EmailServiceImpl emailService;
    private final JwtUtil jwtUtil;

    @Autowired
    public SchedulerController(MonthlyFinancialSummaryServiceImpl financialSummaryService,
                                     EmailServiceImpl emailService,
                               JwtUtil jwtUtil)
    {   this.financialSummaryService = financialSummaryService;
        this.emailService = emailService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Test endpoint to send monthly financial summary via email.
     *
     * @param userId          the ID of the user
     * @param month           the month (1-12)
     * @param year            the year
     * @param recipientEmail  the email address to send the summary to
     * @return ResponseEntity with success or error message
     */
    @PostMapping("/send-monthly-summary")
    public ResponseEntity<String> sendMonthlySummaryEmail(
            @RequestHeader(value = "Authorization", required = false) String authorizationHeader,
            @RequestParam Integer month,
            @RequestParam Integer year,
            @RequestParam String recipientEmail) {

        try {
            Long userId = extractUserIdFromToken(authorizationHeader);
            MonthlyFinancialSummaryDto summary = financialSummaryService
                    .getMonthlyFinancialSummary(userId, month, year);

            emailService.sendMonthlyFinancialSummary(recipientEmail, summary);

            return ResponseEntity.ok("Monthly financial summary email sent successfully to " + recipientEmail);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to send email: " + e.getMessage());
        }
    }

    private Long extractUserIdFromToken(String authorizationHeader) {
        if (authorizationHeader == null || !authorizationHeader.startsWith("Bearer ")) {
            throw new IllegalArgumentException("Authorization token is required");
        }
        String token = authorizationHeader.substring(7);
        return jwtUtil.getUserIdFromToken(token);
    }

    /**
     * Get monthly financial summary without sending email.
     *
     * @param userId the ID of the user
     * @param month  the month (1-12)
     * @param year   the year
     * @return ResponseEntity with MonthlyFinancialSummaryDto
     */
    @GetMapping("/monthly-summary")
    public ResponseEntity<MonthlyFinancialSummaryDto> getMonthlyFinancialSummary(
            @RequestParam Long userId,
            @RequestParam Integer month,
            @RequestParam Integer year) {

        try {
            MonthlyFinancialSummaryDto summary = financialSummaryService
                    .getMonthlyFinancialSummary(userId, month, year);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
    }
}
