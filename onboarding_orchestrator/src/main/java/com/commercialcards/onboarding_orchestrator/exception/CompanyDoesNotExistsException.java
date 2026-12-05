package com.commercialcards.onboarding_orchestrator.exception;

public class CompanyDoesNotExistsException extends NullPointerException {
    public CompanyDoesNotExistsException() {
    }

    public CompanyDoesNotExistsException(String s) {
        super(s);
    }
}
