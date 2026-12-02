package com.commercialcards.onboarding_orchestrator.domain;

import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "onboarding_workflow_history")
public class OnboardingWorkflowHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "history_id", nullable = false, updatable = false)
    private UUID historyId;

    @Column(name = "workflow_id", nullable = false, updatable = false)
    private UUID workflowId;

    @Enumerated(EnumType.STRING)
    @Column(name = "previous_status", length = 30, updatable = false)
    private OnboardingStatus previousStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "new_status", nullable = false, length = 30, updatable = false)
    private OnboardingStatus newStatus;

    @Column(name = "changed_at", nullable = false, updatable = false)
    private Instant changedAt;

    protected OnboardingWorkflowHistory() {}

    public OnboardingWorkflowHistory(UUID workflowId, OnboardingStatus previousStatus, OnboardingStatus newStatus) {
        this.workflowId = workflowId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedAt = Instant.now();
    }

    public UUID getHistoryId() { return historyId; }
    public UUID getWorkflowId() { return workflowId; }
    public OnboardingStatus getPreviousStatus() { return previousStatus; }
    public OnboardingStatus getNewStatus() { return newStatus; }
    public Instant getChangedAt() { return changedAt; }
}
