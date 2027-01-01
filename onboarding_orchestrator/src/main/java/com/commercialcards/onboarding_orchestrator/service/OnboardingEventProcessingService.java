package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.domain.ProcessedEvent;
import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import com.commercialcards.onboarding_orchestrator.event.OnboardingWorkflowCreatedEvent;
import com.commercialcards.onboarding_orchestrator.exception.OnboardingWorkflowNotFoundException;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowRepository;
import com.commercialcards.onboarding_orchestrator.repository.ProcessedEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class OnboardingEventProcessingService {

    private final ProcessedEventRepository processedEventRepository;
    private final OnboardingWorkflowRepository onboardingWorkflowRepository;
    private final OnboardingWorkflowService onboardingWorkflowService;

    public OnboardingEventProcessingService(
            ProcessedEventRepository processedEventRepository, OnboardingWorkflowRepository onboardingWorkflowRepository, OnboardingWorkflowService onboardingWorkflowService) {
        this.processedEventRepository = processedEventRepository;
        this.onboardingWorkflowRepository = onboardingWorkflowRepository;
        this.onboardingWorkflowService = onboardingWorkflowService;
    }

    @Transactional
    public void process(OnboardingWorkflowCreatedEvent event) {

        // 1. Validate event and mandatory identifiers
        if (event == null) {
            throw new IllegalArgumentException("Kafka event cannot be null");
        }

        if (event.eventId() == null) {
            throw new IllegalArgumentException("Event ID cannot be null");
        }

        if (event.workflowId() == null) {
            throw new IllegalArgumentException("Workflow ID cannot be null");
        }

        if (event.companyId() == null) {
            throw new IllegalArgumentException("Company ID cannot be null");
        }
        if (processedEventRepository.existsByEventId(event.eventId())) {
            return;
        }
        UUID eventWorkflowId = event.workflowId();
        Optional<OnboardingWorkflow> workflow = onboardingWorkflowRepository.findById(eventWorkflowId);
        if (workflow.isPresent()) {
            if (workflow.get().getCompanyId()!=null){
                if(workflow.get().getCompanyId().equals(event.companyId())) {
                    boolean initialOnboardingStatus = workflow.get().getOnboardingStatus() == OnboardingStatus.RECEIVED;
                    if (initialOnboardingStatus) {
                        onboardingWorkflowService.validateCompanyWorkflow(eventWorkflowId);
                    } else {
                        throw new RuntimeException("Initial Onboarding Status is incorrect");
                    }
                }
                else
                    throw new RuntimeException("Company Ids mismatch for workflow and kafka event");
            }else
                throw new RuntimeException("Company Id is null from either workflow or kafka event");
        }else{
            throw new OnboardingWorkflowNotFoundException("Workflow does not exists");
        }
        ProcessedEvent processedEvent = new ProcessedEvent(
                null,
                event.eventId(),
                "ONBOARDING_WORKFLOW_CREATED",
                "onboarding-workflow-consumer"
        );
        processedEventRepository.saveAndFlush(processedEvent);
    }
}
