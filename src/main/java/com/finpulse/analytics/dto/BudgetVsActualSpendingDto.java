package com.finpulse.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BudgetVsActualSpendingDto {

    private Long categoryId;

    private String categoryName;

    private BigDecimal budgetedAmount;

    private BigDecimal actualSpending;

    private BigDecimal remainingSpending;

    private String status; // "Under Budget", "On Budget", "Over Budget"
}
