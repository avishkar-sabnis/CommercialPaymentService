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
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiConsumer;

@Component
public class OutboxEventPublisher {

    OutboxEventRepository outboxEventRepository;
    KafkaTemplate<String, String> kafkaTemplate;
    private final Set<UUID> inFlightEvents = ConcurrentHashMap.newKeySet();
    Logger log = LoggerFactory.getLogger(OutboxEventPublisher.class);

    public OutboxEventPublisher(OutboxEventRepository outboxEventRepository,KafkaTemplate<String,String> kafkaTemplate) {
        this.kafkaTemplate=kafkaTemplate;
        this.outboxEventRepository = outboxEventRepository;
    }


    public List<OutboxEvent> checkOutboxTable(){
        return outboxEventRepository.findByStatusOrderByCreatedAtAsc(OutboxEventStatus.PENDING);
    }

    public void publishMessage(String topic, String key, OutboxEvent outboxEvent) {
        int retryCount = outboxEvent.getRetryCount();
        try {
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, outboxEvent.getPayload());
            future.whenComplete((result, ex) -> {
                if (ex == null) {
                    try {
                        log.info("Published message=[{}] to topic=[{}] with offset=[{}]",
                                outboxEvent.getPayload(), topic, result.getRecordMetadata().offset());
                        outboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
                        outboxEvent.setPublishedAt(Instant.now());
                        outboxEventRepository.save(outboxEvent);
                    } finally {
                        inFlightEvents.remove(outboxEvent.getEventId());
                    }
                } else {
                    try {
                        outboxEvent.setStatus(OutboxEventStatus.PENDING);
                        outboxEvent.setRetryCount(retryCount + 1);
                        outboxEvent.setLastError(ex.getMessage());
                        outboxEventRepository.save(outboxEvent);
                        log.error("Failed to publish message=[{}] due to: {}", outboxEvent.getPayload(), ex.getMessage(), ex);
                    } finally {
                        inFlightEvents.remove(outboxEvent.getEventId());
                    }

                }
            });
        }catch (RuntimeException ex) {

            outboxEvent.setStatus(OutboxEventStatus.PENDING);
            outboxEvent.setRetryCount(retryCount + 1);
            outboxEvent.setLastError(ex.getMessage());

            try {
                outboxEventRepository.save(outboxEvent);
            } finally {
                inFlightEvents.remove(outboxEvent.getEventId());
            }

            log.error("Synchronous Kafka send failure: {}", ex.getMessage(), ex);
        }
    }

    @Scheduled(fixedRate = 5000)
    public void kafkaTopicPublisher() {
        log.info("Scheduler executed");
        List<OutboxEvent> outboxEvent1 = checkOutboxTable();
            for(OutboxEvent loop: outboxEvent1) {
                UUID eventId = loop.getEventId();
                boolean add = inFlightEvents.add(eventId);
                if(add){
                    publishMessage("onboarding.workflow.created",
                                String.valueOf(loop.getAggregateId()), loop);
                }
            }
    }


}
