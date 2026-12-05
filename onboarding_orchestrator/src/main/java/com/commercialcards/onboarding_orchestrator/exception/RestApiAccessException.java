package com.commercialcards.onboarding_orchestrator.exception;

import org.springframework.web.client.ResourceAccessException;

public class RestApiAccessException extends RuntimeException {
    public RestApiAccessException() {
    }

    public RestApiAccessException(String message) {
        super(message);
    }

    public RestApiAccessException(String message, Throwable cause) {
        super(message, cause);
    }

    public RestApiAccessException(Throwable cause) {
        super(cause);
    }

    public RestApiAccessException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
