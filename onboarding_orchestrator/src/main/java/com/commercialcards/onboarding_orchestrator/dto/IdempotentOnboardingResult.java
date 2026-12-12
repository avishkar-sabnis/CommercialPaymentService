package com.commercialcards.onboarding_orchestrator.dto;

public record IdempotentOnboardingResult(
        OnboardingWorkflowResponse onboardingWorkflowResponse,
        boolean isIdempotent
) {
}
