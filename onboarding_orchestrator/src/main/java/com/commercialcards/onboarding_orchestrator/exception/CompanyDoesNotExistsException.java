package com.commercialcards.onboarding_orchestrator.exception;

public class CompanyDoesNotExistsException extends RuntimeException {
    public CompanyDoesNotExistsException() {
    }

    public CompanyDoesNotExistsException(String message) {
        super(message);
    }

    public CompanyDoesNotExistsException(String message, Throwable cause) {
        super(message, cause);
    }

    public CompanyDoesNotExistsException(Throwable cause) {
        super(cause);
    }

    public CompanyDoesNotExistsException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
