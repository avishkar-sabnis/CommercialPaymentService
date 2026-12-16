package com.commercialcards.onboarding_orchestrator.event;

import java.time.Instant;
import java.util.UUID;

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
