package com.commercialcards.onboarding_orchestrator.domain;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.Instant;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record OnboardingWorkflowCreatedEvent(
        UUID eventId,
        UUID workflowId,
        UUID companyId,
        String companyName,
        String companyRegistrationNumber,
        String country,
        String onboardingStatus,
        Instant occurredAt
) {}



