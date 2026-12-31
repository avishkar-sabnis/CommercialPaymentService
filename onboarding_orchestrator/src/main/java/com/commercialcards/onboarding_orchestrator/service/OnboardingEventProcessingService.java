package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.ProcessedEvent;
import com.commercialcards.onboarding_orchestrator.event.OnboardingWorkflowCreatedEvent;
import com.commercialcards.onboarding_orchestrator.repository.ProcessedEventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OnboardingEventProcessingService {

    private final ProcessedEventRepository processedEventRepository;

    public OnboardingEventProcessingService(
            ProcessedEventRepository processedEventRepository) {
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