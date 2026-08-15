package com.finpulse.scheduler.service;

import com.finpulse.scheduler.dto.MonthlyFinancialSummaryDto;

public interface IEmailService {

    void sendMonthlyFinancialSummary(
            String recipientEmail,
            MonthlyFinancialSummaryDto summary
    );
}
