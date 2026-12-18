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
import java.util.concurrent.ExecutionException;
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
        return outboxEventRepository.findByStatusOrderByCreatedAtAsc(OutboxEventStatus.PENDING);
    }

    public CompletableFuture<SendResult<String, String>> publishMessage(String topic, String key, OutboxEvent outboxEvent) {
        CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, outboxEvent.getPayload());

        future.whenComplete((result, ex) -> {
            if (ex == null) {
                log.info("Published message=[{}] to topic=[{}] with offset=[{}]",
                        outboxEvent.getPayload(), topic, result.getRecordMetadata().offset());
                        outboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
                        outboxEvent.setPublishedAt(Instant.now());
                        outboxEventRepository.save(outboxEvent);
            } else {
                    outboxEvent.setStatus(OutboxEventStatus.PENDING);
                    outboxEvent.setRetryCount(outboxEvent.getRetryCount());
                    outboxEvent.setLastError(ex.getMessage());
                    outboxEventRepository.save(outboxEvent);
                    log.error("Failed to publish message=[{}] due to: {}", outboxEvent.getPayload(), ex.getMessage(), ex);
            }
        });

        return future;
    }

    @Scheduled(fixedRate = 5000)
    public void kafkaTopicPublisher() {
        List<OutboxEvent> outboxEvent1 = checkOutboxTable();
            for(OutboxEvent loop: outboxEvent1) {
                CompletableFuture<SendResult<String, String>> sendResultCompletableFuture = publishMessage("onboarding.workflow.created",
                        String.valueOf(loop.getAggregateId()), loop);
            }
    }


}
