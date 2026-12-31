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

@Component
public class OutboxEventPublisher {

    OutboxEventRepository outboxEventRepository;
    KafkaTemplate<String, String> kafkaTemplate;
    OutboxRetryPolicy outboxRetryPolicy;
    private final Set<UUID> inFlightEvents = ConcurrentHashMap.newKeySet();
    Logger log = LoggerFactory.getLogger(OutboxEventPublisher.class);

    public OutboxEventPublisher(OutboxEventRepository outboxEventRepository, KafkaTemplate<String,String> kafkaTemplate,OutboxRetryPolicy outboxRetryPolicy) {
        this.kafkaTemplate=kafkaTemplate;
        this.outboxEventRepository = outboxEventRepository;
        this.outboxRetryPolicy = outboxRetryPolicy;
    }


    public List<OutboxEvent> checkOutboxTable(){
        return outboxEventRepository.findByStatusAndNextAttemptAtLessThanEqualOrderByCreatedAtAsc(OutboxEventStatus.PENDING,Instant.now());
    }

    public void handlePublishFailure(OutboxEvent event, Exception exception){
            Integer retryCount = event.getRetryCount();
            retryCount++;
            Instant nextAttemptedAt = outboxRetryPolicy.calculateNextAttemptAt(retryCount);
            event.setRetryCount(retryCount);
            event.setNextAttemptAt(nextAttemptedAt);
            event.setLastError(exception.getMessage() != null
                ? exception.getMessage()
                : exception.getClass().getSimpleName());
            event.setStatus(OutboxEventStatus.PENDING);
            outboxEventRepository.save(event);
    }

    public void publishMessage(String topic, String key, OutboxEvent outboxEvent) {

        try {
            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, outboxEvent.getPayload());
            future.whenComplete((result, ex) -> {

                if (ex == null) {
                    try {
                        log.info(
                                "Published eventId={} to topic={} offset={}",
                                outboxEvent.getEventId(),
                                topic,
                                result.getRecordMetadata().offset()
                        );

                        outboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
                        outboxEvent.setPublishedAt(Instant.now());
                        outboxEventRepository.save(outboxEvent);

                    } catch (RuntimeException saveException) {
                        log.error(
                                "Kafka publish succeeded but outbox status update failed. eventId={}",
                                outboxEvent.getEventId(),
                                saveException
                        );
                    } finally {
                        inFlightEvents.remove(outboxEvent.getEventId());
                    }

                } else {
                    try {
                        Throwable failure = ex.getCause() != null ? ex.getCause() : ex;

                        handlePublishFailure(
                                outboxEvent,
                                (Exception) failure
                        );

                        log.error(
                                "Failed to publish eventId={}",
                                outboxEvent.getEventId(),
                                ex
                        );

                    } finally {
                        inFlightEvents.remove(outboxEvent.getEventId());
                    }
                }
            });
        }catch (RuntimeException ex) {

            try {
                Throwable failure = ex.getCause() != null ? ex.getCause() : ex;
                handlePublishFailure(outboxEvent, (Exception) failure);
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
