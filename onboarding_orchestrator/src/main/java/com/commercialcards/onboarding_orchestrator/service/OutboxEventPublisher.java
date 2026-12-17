package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OutboxEvent;
import com.commercialcards.onboarding_orchestrator.enums.OutboxEventStatus;
import com.commercialcards.onboarding_orchestrator.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

public class OutboxEventPublisher {

    OutboxEventRepository outboxEventRepository;
    KafkaTemplate<String, String> kafkaTemplate;

    Logger log = LoggerFactory.getLogger(OutboxEventPublisher.class);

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

    public CompletableFuture<SendResult<String, String>> publishMessage(String topic, String key, OutboxEvent outboxEvent) {
        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, outboxEvent.getPayload());

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Published message=[{}] to topic=[{}] with offset=[{}]",
                        outboxEvent.getPayload(), topic, result.getRecordMetadata().offset());
            } else {
                log.error("Failed to publish message=[{}] due to: {}", outboxEvent.getPayload(), ex.getMessage(), ex);
            }
        });
        return future;
    }


    public void kafkaTopicPublisher(OutboxEvent outboxEvent){
        OutboxEvent outboxEvent1 = checkOutboxTable(outboxEvent);

        try {
            CompletableFuture<SendResult<String, String>> sendResultCompletableFuture = publishMessage("onboarding.workflow.created",
                    String.valueOf(outboxEvent1.getAggregateId()), outboxEvent1);
            outboxEvent1.setStatus(OutboxEventStatus.PUBLISHED);
            Consumer<? super SendResult<String, String>> outboxEventConsumer = (Consumer<Object>) o -> {
                OutboxEvent save = outboxEventRepository.save(outboxEvent1);
            };
            sendResultCompletableFuture.thenAccept(outboxEventConsumer);


        } catch (Exception e) {
            outboxEvent1.setStatus(OutboxEventStatus.PENDING);
            Consumer<OutboxEvent> outboxConsumer = o -> {
                OutboxEvent save = outboxEventRepository.save(outboxEvent1);
            };
        }

    }


}
