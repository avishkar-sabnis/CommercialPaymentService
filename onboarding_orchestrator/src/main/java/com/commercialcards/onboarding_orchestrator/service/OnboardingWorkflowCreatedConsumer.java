package com.commercialcards.onboarding_orchestrator.service;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowCreatedEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Component
public class OnboardingWorkflowCreatedConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(OnboardingWorkflowCreatedConsumer.class);

    private final ObjectMapper objectMapper;
    private final OnboardingEventProcessingService processingService;

    public OnboardingWorkflowCreatedConsumer(
            ObjectMapper objectMapper,
            OnboardingEventProcessingService processingService) {
        this.objectMapper = objectMapper;
        this.processingService = processingService;
    }

    @KafkaListener(
            topics = "onboarding.workflow.created",
            groupId = "onboarding-workflow-consumer"
    )
    public void consume(String message) {

        try {
            com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowCreatedEvent event =
                    objectMapper.readValue(
                            message,
                            OnboardingWorkflowCreatedEvent.class
                    );

            processingService.process(event);

            log.info(
                    "Processed onboarding event. eventId={}, workflowId={}, companyId={}",
                    event.eventId(),
                    event.workflowId(),
                    event.companyId()
            );

        } catch (Exception exception) {
            log.error("Failed to process onboarding workflow event", exception);
            throw exception;
        }
    }
}