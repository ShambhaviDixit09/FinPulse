package com.finpulse.analytics.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MonthlyFinancialOverviewDto {

    private BigDecimal totalPlanedBudget;

    private BigDecimal totalExpenses;

    private BigDecimal remainingBudget;

    private BigDecimal budgetUtilizationPercentage;

}
