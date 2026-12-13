package com.commercialcards.onboarding_orchestrator.service;
import com.commercialcards.onboarding_orchestrator.domain.IdempotencyRecord;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowHistory;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.exception.DuplicateIdempotencyKeyException;
import com.commercialcards.onboarding_orchestrator.mapper.OnboardingWorkflowReqMapper;
import com.commercialcards.onboarding_orchestrator.repository.IdempotencyRecordRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowHistoryRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.sql.SQLException;
import java.util.Locale;

@Service
public class OnboardingCreationService {

    private final OnboardingWorkflowRepository onboardingWorkflowRepository;
    private final OnboardingWorkflowHistoryRepository historyRepository;
    private final IdempotencyRecordRepository idempotencyRecordRepository;

    public OnboardingCreationService(
            OnboardingWorkflowRepository onboardingWorkflowRepository,
            OnboardingWorkflowHistoryRepository historyRepository,
            IdempotencyRecordRepository idempotencyRecordRepository) {

        this.onboardingWorkflowRepository = onboardingWorkflowRepository;
        this.historyRepository = historyRepository;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    @Transactional
    public OnboardingWorkflowResponse createNewWorkflow(
            OnboardingWorkflowRequest request,
            String idempotencyKey,
            String requestHash) {

        OnboardingWorkflow workflow =
                OnboardingWorkflowReqMapper.getOnboardingWorkflowRequest(request);

        OnboardingWorkflow savedWorkflow =
                onboardingWorkflowRepository.save(workflow);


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
