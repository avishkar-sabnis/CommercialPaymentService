package com.commercialcards.onboarding_orchestrator.domain;

import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_event")
public class ProcessedEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(name = "eventId", nullable = false, length = 100)
    @NotNull(message = "event id cannot be blank")
    UUID eventId;

    @NotBlank(message = "Event Type cannot be blank")
    @Column(name = "eventType", nullable = false, length = 100)
    String eventType;

    @NotNull(message = "processed at cannot be blank")
    @Column(name = "processed_at", nullable = false, updatable = false)
    Instant processedAt;

    @Column(name = "consumer_name", nullable = false, updatable = false,length = 100)
    @NotNull(message = "consumer Name cannot be blank")
    String consumerName;

    @PrePersist
    protected void onCreate() {
        this.processedAt = Instant.now();
    }

    public ProcessedEvent(UUID id, UUID eventId, String eventType, Instant processedAt, String consumerName) {
        this.id = id;
        this.eventId = eventId;
        this.eventType = eventType;
        this.processedAt = processedAt;
        this.consumerName = consumerName;
    }

    public ProcessedEvent() {
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public Instant getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(Instant processedAt) {
        this.processedAt = processedAt;
    }

    public String getConsumerName() {
        return consumerName;
    }

    public void setConsumerName(String consumerName) {
        this.consumerName = consumerName;
    }
}
