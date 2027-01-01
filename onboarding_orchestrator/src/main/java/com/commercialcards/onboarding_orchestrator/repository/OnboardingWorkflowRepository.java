package com.commercialcards.onboarding_orchestrator.repository;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.UUID;

@Repository
public interface OnboardingWorkflowRepository extends JpaRepository<OnboardingWorkflow, UUID> {
    Page<OnboardingWorkflow> findAllByOnboardingStatus(OnboardingStatus onboardingStatus, Pageable pageable);

    OnboardingWorkflow findWorkflowIdById(UUID eventWorkflowId);
}
