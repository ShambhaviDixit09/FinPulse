package com.finpulse.scheduler.service;

import com.finpulse.scheduler.dto.MonthlyFinancialSummaryDto;

public interface IMonthlyFinancialSummaryService {

    /**
     * Retrieves the monthly financial summary for a user.
     *
     * @param userId the ID of the user
     * @param month  the month (1-12)
     * @param year   the year
     * @return MonthlyFinancialSummaryDto containing the financial summary
     */
    MonthlyFinancialSummaryDto getMonthlyFinancialSummary(Long userId, Integer month, Integer year);
}
