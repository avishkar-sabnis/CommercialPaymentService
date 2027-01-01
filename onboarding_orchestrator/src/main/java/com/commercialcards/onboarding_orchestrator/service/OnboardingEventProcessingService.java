package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.domain.ProcessedEvent;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import com.commercialcards.onboarding_orchestrator.event.OnboardingWorkflowCreatedEvent;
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
        ProcessedEvent processedEvent = new ProcessedEvent(
                null,
                event.eventId(),
                "ONBOARDING_WORKFLOW_CREATED",
                "onboarding-workflow-consumer"
        );
        processedEventRepository.saveAndFlush(processedEvent);

        UUID eventWorkflowId = event.workflowId();
        OnboardingWorkflow workflowIdById = onboardingWorkflowRepository.findByWorkflowId(eventWorkflowId);
        if(workflowIdById.getCompanyId()==event.companyId()){
            if(workflowIdById!=null){
                boolean initialOnboardingStatus = workflowIdById.getOnboardingStatus() == OnboardingStatus.RECEIVED;
                if(initialOnboardingStatus){
                    onboardingWorkflowService.validateCompanyWorkflow(eventWorkflowId);
                }else {
                    try {
                        throw new Exception();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            }
        }


    }
}