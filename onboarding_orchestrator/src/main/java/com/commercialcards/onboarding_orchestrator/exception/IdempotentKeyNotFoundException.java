package com.commercialcards.onboarding_orchestrator.exception;

public class IdempotentKeyNotFoundException extends RuntimeException {
    public IdempotentKeyNotFoundException() {
    }

    public IdempotentKeyNotFoundException(String message) {
        super(message);
    }

    public IdempotentKeyNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public IdempotentKeyNotFoundException(Throwable cause) {
        super(cause);
    }

    public IdempotentKeyNotFoundException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
