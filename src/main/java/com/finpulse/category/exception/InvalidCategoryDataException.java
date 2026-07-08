package com.finpulse.category.exception;

public class InvalidCategoryDataException extends RuntimeException {
    public InvalidCategoryDataException(String message) {
        super(message);
    }

    public InvalidCategoryDataException(String message, Throwable cause) {
        super(message, cause);
    }
}
