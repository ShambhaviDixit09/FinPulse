package com.finpulse.kafka;

import com.finpulse.budget.entity.Budget;
import com.finpulse.budget.service.BudgetSpendingService;
import com.finpulse.common.constants.NotificationConstants;
import com.finpulse.expense.event.ExpenseCreatedEvent;
import com.finpulse.notification.dto.CreateNotificationDto;
import com.finpulse.notification.enums.NotificationType;
import com.finpulse.notification.service.INotificationService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Optional;

/**
 * Kafka listener for consuming ExpenseCreatedEvent.
 * Automatically creates a notification when an expense is created.
 * Also checks budget thresholds and creates warning/exceeded notifications.
 */
@Service
@Slf4j
public class ExpenseNotificationConsumer {

    private final INotificationService notificationService;
    private final BudgetSpendingService budgetSpendingService;

    @Value("${notification.budget-warning-threshold:80}")
    private int budgetWarningThreshold;

    @Value("${notification.budget-exceeded-threshold:100}")
    private int budgetExceededThreshold;

    @Autowired
    public ExpenseNotificationConsumer(INotificationService notificationService, 
                                       BudgetSpendingService budgetSpendingService) {
        this.notificationService = notificationService;
        this.budgetSpendingService = budgetSpendingService;
    }

    /**
     * Consumes ExpenseCreatedEvent from Kafka topic and creates notifications.
     * Handles both expense notification and budget threshold notifications.
     *
     * @param event the expense created event
     */
    @KafkaListener(
            topics = "FINPULSE-EXPENSE",
            groupId = "expense-notification-consumer-group"
    )
    public void consumeExpenseCreatedEvent(ExpenseCreatedEvent event) {
        try {
            log.info("Received ExpenseCreatedEvent for user: {}, expense: {}", event.getUserId(), event.getExpenseId());

            // Create basic expense added notification
            createExpenseAddedNotification(event);

            // Check budget thresholds and create budget notifications if needed
            checkAndCreateBudgetNotification(event);

            log.info("Notifications created successfully for user: {}", event.getUserId());
        } catch (Exception e) {
            log.error("Error processing ExpenseCreatedEvent: {}", e.getMessage(), e);
            // Don't rethrow to allow Kafka to continue processing other messages
        }
    }

    /**
     * Creates an EXPENSE_ADDED notification for the expense.
     */
    private void createExpenseAddedNotification(ExpenseCreatedEvent event) {
        String formattedAmount = formatAmount(event.getAmount());

        CreateNotificationDto notificationDto = new CreateNotificationDto();
        notificationDto.setNotificationType(NotificationType.EXPENSE_ADDED);
        notificationDto.setTitle("💰 Expense Added Successfully");
        notificationDto.setMessage(String.format(
                "💰 Expense of %s added successfully under %s.",
                formattedAmount,
                event.getCategoryName()
        ));
        notificationDto.setCategoryId(event.getCategoryId());

        notificationService.createNotification(event.getUserId(), notificationDto);
    }

    /**
     * Checks if budget threshold is crossed and creates appropriate notification.
     */
    private void checkAndCreateBudgetNotification(ExpenseCreatedEvent event) {
        try {
            // Find the budget for this expense
            Optional<Budget> budgetOptional = budgetSpendingService.getBudgetForExpense(
                    event.getUserId(),
                    event.getCategoryId(),
                    event.getExpenseDate()
            );

            if (budgetOptional.isEmpty()) {
                log.debug("No budget found for user: {}, category: {}, date: {}", 
                         event.getUserId(), event.getCategoryId(), event.getExpenseDate());
                return;
            }

            Budget budget = budgetOptional.get();

            // Calculate current spending percentage
            BigDecimal spentAmount = budgetSpendingService.calculateMonthlySpentAmount(
                    event.getUserId(),
                    event.getCategoryId(),
                    event.getExpenseDate().getMonthValue(),
                    event.getExpenseDate().getYear()
            );

            BigDecimal percentage = budgetSpendingService.calculateBudgetPercentage(
                    spentAmount,
                    budget.getAllocatedAmount()
            );

            log.info("Budget check for user: {}, budget: {}, spent: {}, percentage: {}%",
                    event.getUserId(), budget.getBudgetId(), spentAmount, percentage);

            // Check if budget exceeded
            if (percentage.intValue() >= budgetExceededThreshold) {
                createBudgetExceededNotification(event, budget, spentAmount, percentage);
            }
            // Check if budget warning threshold reached (but not exceeded)
            else if (percentage.intValue() >= budgetWarningThreshold) {
                createBudgetWarningNotification(event, budget, spentAmount, percentage);
            }
        } catch (Exception e) {
            log.error("Error checking budget thresholds for expense: {}", event.getExpenseId(), e);
        }
    }

    /**
     * Creates a BUDGET_WARNING notification.
     */
    private void createBudgetWarningNotification(ExpenseCreatedEvent event, Budget budget, 
                                                 BigDecimal spent, BigDecimal percentage) {
        // Check if warning already sent for this budget to avoid spam
        Optional<Object> existingWarning = notificationService
                .findLatestBudgetNotification(event.getUserId(), budget.getBudgetId(), NotificationType.BUDGET_WARNING)
                .map(n -> n);

        if (existingWarning.isPresent()) {
            log.debug("Budget warning already exists for budget: {}", budget.getBudgetId());
            return;
        }

        String formattedSpent = formatAmount(spent);
        String formattedBudget = formatAmount(budget.getAllocatedAmount());
        
        String title = NotificationConstants.BUDGET_WARNING_TITLE;
        String message = String.format(
                NotificationConstants.BUDGET_WARNING_MESSAGE,
                percentage + "%",
                event.getCategoryName(),
                formattedSpent,
                formattedBudget
        );

        notificationService.createBudgetNotification(
                event.getUserId(),
                budget.getBudgetId(),
                event.getCategoryId(),
                title,
                message,
                NotificationType.BUDGET_WARNING
        );

        log.info("Budget warning notification created for user: {}, budget: {}", 
                event.getUserId(), budget.getBudgetId());
    }

    /**
     * Creates a BUDGET_EXCEEDED notification.
     */
    private void createBudgetExceededNotification(ExpenseCreatedEvent event, Budget budget,
                                                  BigDecimal spent, BigDecimal percentage) {
        // Check if exceeded notification already sent for this budget
        Optional<Object> existingExceeded = notificationService
                .findLatestBudgetNotification(event.getUserId(), budget.getBudgetId(), NotificationType.BUDGET_EXCEEDED)
                .map(n -> n);

        if (existingExceeded.isPresent()) {
            log.debug("Budget exceeded notification already exists for budget: {}", budget.getBudgetId());
            return;
        }

        String formattedSpent = formatAmount(spent);
        String formattedBudget = formatAmount(budget.getAllocatedAmount());

        String title = NotificationConstants.BUDGET_EXCEEDED_TITLE;
        String message = String.format(
                NotificationConstants.BUDGET_EXCEEDED_MESSAGE,
                event.getCategoryName(),
                formattedSpent,
                formattedBudget
        );

        notificationService.createBudgetNotification(
                event.getUserId(),
                budget.getBudgetId(),
                event.getCategoryId(),
                title,
                message,
                NotificationType.BUDGET_EXCEEDED
        );

        log.info("Budget exceeded notification created for user: {}, budget: {}",
                event.getUserId(), budget.getBudgetId());
    }

    /**
     * Formats the amount as Indian Rupees (₹)
     *
     * @param amount the amount to format
     * @return formatted amount string
     */
    private String formatAmount(BigDecimal amount) {
        if (amount == null) {
            return "₹0.00";
        }

        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.US);
        DecimalFormat formatter = new DecimalFormat("#,##0.00", symbols);
        return "₹" + formatter.format(amount);
    }
}


