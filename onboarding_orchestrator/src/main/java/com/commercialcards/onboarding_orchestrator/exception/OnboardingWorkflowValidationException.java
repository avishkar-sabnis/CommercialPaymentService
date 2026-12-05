package com.commercialcards.onboarding_orchestrator.exception;

public class OnboardingWorkflowValidationException extends RuntimeException {

    public OnboardingWorkflowValidationException() {
    }

    public OnboardingWorkflowValidationException(String message) {
        super(message);
    }

    public OnboardingWorkflowValidationException(String message, Throwable cause) {
        super(message, cause);
    }

    public OnboardingWorkflowValidationException(Throwable cause) {
        super(cause);
    }

    public OnboardingWorkflowValidationException(String message, Throwable cause, boolean enableSuppression, boolean writableStackTrace) {
        super(message, cause, enableSuppression, writableStackTrace);
    }
}
