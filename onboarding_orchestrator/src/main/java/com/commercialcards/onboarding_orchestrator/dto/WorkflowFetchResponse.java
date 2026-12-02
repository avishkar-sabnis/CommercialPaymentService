package com.commercialcards.onboarding_orchestrator.dto;

import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;

import java.time.Instant;
import java.util.UUID;

public class WorkflowFetchResponse {

    private UUID workflowId;
    private OnboardingStatus onboardingStatus;
    private Instant updatedDate;

    public WorkflowFetchResponse() {
    }

    public WorkflowFetchResponse(UUID workflowId, OnboardingStatus onboardingStatus, Instant updatedDate) {
        this.workflowId = workflowId;
        this.onboardingStatus = onboardingStatus;
        this.updatedDate = updatedDate;
    }

    public UUID getWorkflowId() {
        return workflowId;
    }

    public void setWorkflowId(UUID workflowId) {
        this.workflowId = workflowId;
    }

    public OnboardingStatus getOnboardingStatus() {
        return onboardingStatus;
    }

    public void setOnboardingStatus(OnboardingStatus onboardingStatus) {
        this.onboardingStatus = onboardingStatus;
    }

    public Instant getUpdatedDate() {
        return updatedDate;
    }

    public void setUpdatedDate(Instant updatedDate) {
        this.updatedDate = updatedDate;
    }
}
