package com.commercialcards.onboarding_orchestrator.dto;

import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import java.time.Instant;
import java.util.UUID;

public record OnboardingWorkflowHistoryResponse(
        UUID historyId,
        UUID workflowId,
        OnboardingStatus previousStatus,
        OnboardingStatus newStatus,
        Instant changedAt
) {}
