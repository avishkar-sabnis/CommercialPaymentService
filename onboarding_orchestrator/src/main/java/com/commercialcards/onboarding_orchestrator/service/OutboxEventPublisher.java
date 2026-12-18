package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OutboxEvent;
import com.commercialcards.onboarding_orchestrator.enums.OutboxEventStatus;
import com.commercialcards.onboarding_orchestrator.repository.OutboxEventRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Supplier;

@Component
public class OutboxEventPublisher {

    OutboxEventRepository outboxEventRepository;
    KafkaTemplate<String, String> kafkaTemplate;

    Logger log = LoggerFactory.getLogger(OutboxEventPublisher.class);

    public OutboxEventPublisher(OutboxEventRepository outboxEventRepository,KafkaTemplate<String,String> kafkaTemplate) {
        this.kafkaTemplate=kafkaTemplate;
        this.outboxEventRepository = outboxEventRepository;
    }


    public List<OutboxEvent> checkOutboxTable(){
        List<OutboxEvent> outboxEvents = outboxEventRepository.findByStatusOrderByCreatedAtAsc();
        for(OutboxEvent loop: outboxEvents) {
            if (loop.getStatus() == OutboxEventStatus.PENDING) {
                return outboxEvents;
            } else
                return null;
        }

        return outboxEvents;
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
        outboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
        outboxEvent.setPublishedAt(Instant.now());
        return future;
    }


    public void kafkaTopicPublisher(OutboxEvent outboxEvent){
        List<OutboxEvent> outboxEvent1 = checkOutboxTable();
        try {
            for(OutboxEvent loop: outboxEvent1) {
                CompletableFuture<SendResult<String, String>> sendResultCompletableFuture = publishMessage("onboarding.workflow.created",
                        String.valueOf(loop.getAggregateId()), loop);
                Consumer<? super SendResult<String, String>> outboxEventConsumer = (Consumer<Object>) o -> {

                    OutboxEvent save = outboxEventRepository.save(loop);
                };
                sendResultCompletableFuture.thenAccept(outboxEventConsumer);
            }


        } catch (Exception e) {
            for (OutboxEvent loop : outboxEvent1) {
                loop.setStatus(OutboxEventStatus.PENDING);
                Consumer<OutboxEvent> outboxConsumer = o -> {
                    OutboxEvent save = outboxEventRepository.save(loop);
                };
                outboxConsumer.accept(loop);
            }
        }

    }


}
