package com.commercialcards.onboarding_orchestrator.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_event")
public class ProcessedEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID eventId;

    @NotBlank(message = "Event Type cannot be blank")
    @Column(name = "eventType", nullable = false, length = 100)
    String eventType;

    @Column(name = "processed_at", nullable = false, updatable = false)
    Instant processedAt;

    @Column(name = "consumer_name", nullable = false, updatable = false)
    String consumerName;


}
