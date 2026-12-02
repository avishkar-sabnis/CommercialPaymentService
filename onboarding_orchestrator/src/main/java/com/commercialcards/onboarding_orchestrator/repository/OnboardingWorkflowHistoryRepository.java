package com.commercialcards.onboarding_orchestrator.repository;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.UUID;

@Repository
public interface OnboardingWorkflowHistoryRepository extends JpaRepository<OnboardingWorkflowHistory, UUID> {
    List<OnboardingWorkflowHistory> findByWorkflowIdOrderByChangedAtAsc(UUID workflowId);
}
