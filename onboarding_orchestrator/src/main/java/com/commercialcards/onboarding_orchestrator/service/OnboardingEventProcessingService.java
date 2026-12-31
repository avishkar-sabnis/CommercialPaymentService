package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowCreatedEvent;
import com.commercialcards.onboarding_orchestrator.domain.ProcessedEvent;
import com.commercialcards.onboarding_orchestrator.repository.ProcessedEventRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

@Component
public class OnboardingEventProcessingService {

    ProcessedEventRepository processedEventRepository;

    public OnboardingEventProcessingService(ProcessedEventRepository processedEventRepository) {
        this.processedEventRepository = processedEventRepository;
    }

    @Transactional
    public void process(OnboardingWorkflowCreatedEvent event) {

        if (event == null || event.eventId() == null) {
            throw new IllegalArgumentException(
                    "Event or event ID cannot be null");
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

    }

}
