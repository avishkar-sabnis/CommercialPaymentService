package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowCreatedEvent;
import com.commercialcards.onboarding_orchestrator.repository.OutboxEventRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class OnboardingConsumerService {

    OutboxEventRepository outboxEventRepository;

    public OnboardingConsumerService(OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @KafkaListener(topics = "onboarding.workflow.created")
    public void listen(OnboardingWorkflowCreatedEvent onboardingWorkflowCreatedEvent) {

        UUID eventId = onboardingWorkflowCreatedEvent.eventId();
        UUID processedEventId = outboxEventRepository.findByEventId(eventId);
        if(processedEventId==eventId){
            //skip processing
        }
        else {
            //map outboxevent fields to onboardingWorkflowCreatedEvent and save to db
            outboxEventRepository.save(onboardingWorkflowCreatedEvent);
        }

    }

}
