package com.commercialcards.onboarding_orchestrator.exception;

import org.springframework.dao.DataIntegrityViolationException;

public class DuplicateIdempotencyKeyException extends RuntimeException {
    public DuplicateIdempotencyKeyException() {
    }

    public DuplicateIdempotencyKeyException(String message) {
        super(message);
    }

    public DuplicateIdempotencyKeyException(String message, Throwable cause) {
        super(message, cause);
    }

    public DuplicateIdempotencyKeyException(Throwable cause) {
        super(cause);
    }

    public DuplicateIdempotencyKeyException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
