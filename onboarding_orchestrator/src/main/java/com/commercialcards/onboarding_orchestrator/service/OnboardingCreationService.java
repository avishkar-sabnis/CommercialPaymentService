package com.commercialcards.onboarding_orchestrator.service;
import com.commercialcards.onboarding_orchestrator.domain.IdempotencyRecord;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowHistory;
import com.commercialcards.onboarding_orchestrator.domain.OutboxEvent;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.enums.OutboxEventStatus;
import com.commercialcards.onboarding_orchestrator.event.OnboardingWorkflowCreatedEvent;
import com.commercialcards.onboarding_orchestrator.exception.DuplicateIdempotencyKeyException;
import com.commercialcards.onboarding_orchestrator.mapper.OnboardingWorkflowReqMapper;
import com.commercialcards.onboarding_orchestrator.repository.IdempotencyRecordRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowHistoryRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowRepository;
import com.commercialcards.onboarding_orchestrator.repository.OutboxEventRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.sql.SQLException;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

@Service
public class OnboardingCreationService {

    private final OnboardingWorkflowRepository onboardingWorkflowRepository;
    private final OnboardingWorkflowHistoryRepository historyRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;

    public OnboardingCreationService(
            OnboardingWorkflowRepository onboardingWorkflowRepository,
            OnboardingWorkflowHistoryRepository historyRepository,
            IdempotencyRecordRepository idempotencyRecordRepository, OutboxEventRepository outboxEventRepository, ObjectMapper objectMapper) {

        this.onboardingWorkflowRepository = onboardingWorkflowRepository;
        this.historyRepository = historyRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public OnboardingWorkflowResponse createNewWorkflow(OnboardingWorkflowRequest request, String idempotencyKey, String requestHash) {

        OnboardingWorkflow workflow = OnboardingWorkflowReqMapper.getOnboardingWorkflowRequest(request);

        OnboardingWorkflow savedWorkflow = onboardingWorkflowRepository.save(workflow);

        //save current state onto history of workflow
        OnboardingWorkflowHistory history =
                new OnboardingWorkflowHistory(
                        savedWorkflow.getWorkflowId(),
                        null,
                        savedWorkflow.getOnboardingStatus()
                );
        historyRepository.save(history);


        //Create idempotent record and save that during saving the workflow
        IdempotencyRecord idempotencyRecord = new IdempotencyRecord();
        idempotencyRecord.setIdempotencyKey(idempotencyKey);
        idempotencyRecord.setRequestHash(requestHash);
        idempotencyRecord.setWorkflowId(savedWorkflow.getWorkflowId());

        try {
            idempotencyRecordRepository.saveAndFlush(idempotencyRecord);
        } catch (DataIntegrityViolationException exception) {
            //if same idempotent key exists in idempotency_records table then throw this exception
            if (isDuplicateIdempotencyKey(exception)) {
                throw new DuplicateIdempotencyKeyException(
                        "Concurrent request used an existing idempotency key",
                        exception);
            }
            throw exception;
        }
        // 4. Create event identifier
        UUID eventId = UUID.randomUUID();

        // 5. Build event payload
        OnboardingWorkflowCreatedEvent event =
                new OnboardingWorkflowCreatedEvent(
                        eventId,
                        savedWorkflow.getWorkflowId(),
                        savedWorkflow.getCompanyId(),
                        savedWorkflow.getCompanyName(),
                        savedWorkflow.getCompanyRegistrationNumber(),
                        savedWorkflow.getCountry(),
                        savedWorkflow.getOnboardingStatus().name(),
                        savedWorkflow.getCreatedDate()
                );
        String payload;
        try {
            payload = objectMapper.writeValueAsString(event);
        } catch (Exception exception) {
            throw new IllegalStateException(
                    "Failed to serialize onboarding workflow event",
                    exception
            );
        }

        OutboxEvent outboxEvent = new OutboxEvent();
        int retryCount = outboxEvent.getRetryCount();
        outboxEvent.setEventId(eventId);
        outboxEvent.setCreatedAt(savedWorkflow.getCreatedDate());
        outboxEvent.setPayload(payload);
        outboxEvent.setPublishedAt(Instant.now());
        outboxEvent.setAggregateId(savedWorkflow.getWorkflowId());
        outboxEvent.setAggregateType("ONBOARDING_WORKFLOW");
        try {
            outboxEventRepository.save(outboxEvent);
            outboxEvent.setEventType("ONBOARDING_WORKFLOW_CREATED");
            outboxEvent.setStatus(OutboxEventStatus.PUBLISHED);
            outboxEvent.setRetryCount(retryCount);
        } catch (Exception exception) {
            retryCount++;
            outboxEvent.setStatus(OutboxEventStatus.PENDING);
            outboxEvent.setEventType("ONBOARDING_WORKFLOW_FAILED");
            outboxEvent.setRetryCount(retryCount);
            throw exception;
        }
        return OnboardingWorkflowReqMapper
                .getOnboardingWorkflowResponse(savedWorkflow);
    }



    private boolean isDuplicateIdempotencyKey(Throwable exception) {
        Throwable current = exception;
        while (current != null) {
            if (current instanceof SQLException sqlException) {
                if (sqlException.getErrorCode() == 1062) {
                    String message = sqlException.getMessage()
                            .toLowerCase(Locale.ROOT);
                    return message.contains("idempotency_key");
                }
            }
            current = current.getCause();
        }
        return false;
    }
}
