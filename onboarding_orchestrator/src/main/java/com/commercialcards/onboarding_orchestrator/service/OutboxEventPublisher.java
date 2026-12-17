package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OutboxEvent;
import com.commercialcards.onboarding_orchestrator.enums.OutboxEventStatus;
import com.commercialcards.onboarding_orchestrator.repository.OutboxEventRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class OutboxEventPublisher {

    OutboxEventRepository outboxEventRepository;
    KafkaTemplate<String, String> kafkaTemplate;

    public OutboxEventPublisher(OutboxEventRepository outboxEventRepository) {
        this.outboxEventRepository = outboxEventRepository;
    }

    @Scheduled(fixedRate = 5000)
    public OutboxEvent checkOutboxTable(OutboxEvent outboxEvent){
        OutboxEvent outboxEvents = outboxEventRepository.findByStatus(outboxEvent.getStatus());
        if(outboxEvents.getStatus()== OutboxEventStatus.PENDING){
            return outboxEvents;
        }else
            return null;
    }


    public void kafkaTopicPublisher(OutboxEvent outboxEvent){
        OutboxEvent outboxEvent1 = checkOutboxTable(outboxEvent);
        try{
            Supplier<OutboxEvent> eventSupplier = () -> {
                kafkaTemplate.send("onboarding.workflow.created",
                        String.valueOf(outboxEvent1.getAggregateId()), outboxEvent1.getPayload());
                return outboxEvent1;
            };

            CompletableFuture<OutboxEvent> outboxEventCompletableFuture =
                    CompletableFuture.supplyAsync(eventSupplier);

            outboxEvent1.setStatus(OutboxEventStatus.PUBLISHED);

            Consumer<OutboxEvent> outboxConsumer = o -> {
                OutboxEvent save = outboxEventRepository.save(outboxEvent1);
            };

            outboxEventCompletableFuture.thenAccept(outboxConsumer);
        } catch (Exception e) {
            outboxEvent1.setStatus(OutboxEventStatus.PENDING);

            Consumer<OutboxEvent> outboxConsumer = o -> {
                OutboxEvent save = outboxEventRepository.save(outboxEvent1);
            };
        }

    }


}
