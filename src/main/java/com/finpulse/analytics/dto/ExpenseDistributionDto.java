package com.finpulse.analytics.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExpenseDistributionDto {

    private Long categoryId;

    private String categoryName;

    private BigDecimal totalExpense;

    private BigDecimal percentageContribution;
}
