package com.commercialcards.onboarding_orchestrator.domain;

import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

@Table(name="idempotency_records")
@Entity
public record IdempotencyRecord() {


    @Column(name="idempotency_id")
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private static UUID idempotency_id;

    @Column(name="idempotency_key")
    @NotNull
    @Max(value = 100)
    private static String idempotency_key;

    @NotNull
    @Max(value = 64)
    @Column(name="requestHash")
    private static String requestHash;

    @NotNull
    @Column(name="workflowId")
    private static UUID workflowId;

    @Column(name="createdAt")
    @NotNull
    private static Instant createdAt;

    @PrePersist
    private void onCreate() {
        createdAt = Instant.now();

    }



}
