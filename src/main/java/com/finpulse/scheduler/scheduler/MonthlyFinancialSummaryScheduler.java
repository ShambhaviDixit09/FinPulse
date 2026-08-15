package com.finpulse.scheduler.scheduler;

import com.finpulse.auth.etity.FinPulseAuthEntity;
import com.finpulse.auth.repository.IFinPulseAuthRepository;
import com.finpulse.scheduler.dto.MonthlyFinancialSummaryDto;
import com.finpulse.scheduler.service.IEmailService;
import com.finpulse.scheduler.service.IMonthlyFinancialSummaryService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.YearMonth;
import java.util.List;

@Component
public class MonthlyFinancialSummaryScheduler {

    private final IFinPulseAuthRepository authRepository;
    private final IMonthlyFinancialSummaryService summaryService;
    private final IEmailService emailService;

    public MonthlyFinancialSummaryScheduler(
            IFinPulseAuthRepository authRepository,
            IMonthlyFinancialSummaryService summaryService,
            IEmailService emailService) {

        this.authRepository = authRepository;
        this.summaryService = summaryService;
        this.emailService = emailService;
    }

    @Scheduled(cron = "0 0 9 1 * *")
    public void sendMonthlyFinancialSummaries() {

        YearMonth previousMonth = YearMonth.now().minusMonths(1);

        int month = previousMonth.getMonthValue();
        int year = previousMonth.getYear();

        List<FinPulseAuthEntity> users = authRepository.findAll();

        for (FinPulseAuthEntity user : users) {

            try {
                MonthlyFinancialSummaryDto summary =
                        summaryService.getMonthlyFinancialSummary(
                                user.getId(),
                                month,
                                year
                        );

                emailService.sendMonthlyFinancialSummary(
                        user.getEmail(),
                        summary
                );

            } catch (Exception e) {
                // Log failure for this user
                // Continue with the next user
            }
        }
    }
}