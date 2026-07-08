package com.finpulse.budget.exception;

public class InvalidBudgetDataException extends RuntimeException {
    public InvalidBudgetDataException(String message) {
        super(message);
    }

    public InvalidBudgetDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
