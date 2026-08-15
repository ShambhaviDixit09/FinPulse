package com.finpulse.constants;

/**
 * Constants for notification thresholds and messages.
 */
public class NotificationConstants {
    
    public static final int DEFAULT_BUDGET_WARNING_THRESHOLD = 80;
    public static final int DEFAULT_BUDGET_EXCEEDED_THRESHOLD = 100;
    
    // Budget notification messages
    public static final String BUDGET_WARNING_TITLE = "⚠️ Budget Warning";
    public static final String BUDGET_WARNING_MESSAGE = "⚠️ You've used %s of your %s budget. (Current: %s | Budget: %s)";
    
    public static final String BUDGET_EXCEEDED_TITLE = "🚨 Budget Exceeded";
    public static final String BUDGET_EXCEEDED_MESSAGE = "🚨 You've exceeded your %s budget! (Current: %s | Budget: %s)";
    
    private NotificationConstants() {
        // Utility class - prevent instantiation
    }
}
