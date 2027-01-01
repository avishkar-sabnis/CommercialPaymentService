package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.domain.ProcessedEvent;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import com.commercialcards.onboarding_orchestrator.event.OnboardingWorkflowCreatedEvent;
import com.commercialcards.onboarding_orchestrator.exception.OnboardingWorkflowNotFoundException;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowRepository;
import com.commercialcards.onboarding_orchestrator.repository.ProcessedEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        if (event == null || event.eventId() == null) {
            throw new IllegalArgumentException("Event or event ID cannot be null");
        }
        if (processedEventRepository.existsByEventId(event.eventId())) {
            return;
        }
        UUID eventWorkflowId = event.workflowId();
        OnboardingWorkflow workflow = onboardingWorkflowRepository.findByWorkflowId(eventWorkflowId);
        if (workflow != null) {
            if (workflow.getCompanyId()!=null && event.companyId()!=null){
                if(workflow.getCompanyId().equals(event.companyId())) {
                    boolean initialOnboardingStatus = workflow.getOnboardingStatus() == OnboardingStatus.RECEIVED;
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
