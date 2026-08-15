package com.finpulse.scheduler.service;

import com.finpulse.scheduler.dto.MonthlyFinancialSummaryDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailServiceImpl implements IEmailService {

    private final JavaMailSender mailSender;

    @Autowired
    public EmailServiceImpl(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void sendMonthlyFinancialSummary(
            String recipientEmail,
            MonthlyFinancialSummaryDto summary) {

        SimpleMailMessage message = new SimpleMailMessage();

        message.setTo(recipientEmail);
        message.setSubject(
                "FinPulse Monthly Financial Summary - " + summary.getMonth()
        );

        String body = String.format("""
                Hello,

                Here is your financial summary for %s.

                Total Budget: ₹%s
                Total Expenses: ₹%s
                Remaining Budget: ₹%s
                Budget Utilization: %s%%
                Total Transactions: %d

                Thank you for using FinPulse!
                """,
                summary.getMonth(),
                summary.getTotalBudget(),
                summary.getTotalExpenses(),
                summary.getRemainingBudget(),
                summary.getBudgetUtilizationPercentage(),
                summary.getTotalTransactions()
        );

        message.setText(body);

        mailSender.send(message);
    }
}
