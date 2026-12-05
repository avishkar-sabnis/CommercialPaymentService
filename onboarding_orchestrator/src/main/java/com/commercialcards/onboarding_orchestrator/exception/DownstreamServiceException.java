package com.commercialcards.onboarding_orchestrator.exception;

import org.springframework.web.client.HttpServerErrorException;

public class DownstreamServiceException extends RuntimeException {
    public DownstreamServiceException() {
    }

    public DownstreamServiceException(String message) {
        super(message);
    }

    public DownstreamServiceException(String message, Throwable cause) {
        super(message, cause);
    }

    public DownstreamServiceException(Throwable cause) {
        super(cause);
    }

    public DownstreamServiceException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
