package com.finpulse.scheduler.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyFinancialSummaryDto {

    private Long userId;

    private String month;

    private BigDecimal totalExpenses;

    private BigDecimal totalBudget;

    private BigDecimal remainingBudget;

    private BigDecimal budgetUtilizationPercentage;

    private Long totalTransactions;
}
