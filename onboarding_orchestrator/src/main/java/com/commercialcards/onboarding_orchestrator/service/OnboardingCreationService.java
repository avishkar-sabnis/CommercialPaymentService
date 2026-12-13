package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.repository.IdempotencyRecordRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowHistoryRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowRepository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.commercialcards.onboarding_orchestrator.domain.IdempotencyRecord;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowHistory;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.mapper.OnboardingWorkflowReqMapper;
import com.commercialcards.onboarding_orchestrator.repository.IdempotencyRecordRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowHistoryRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

        OnboardingWorkflowHistory history =
                new OnboardingWorkflowHistory(
                        savedWorkflow.getWorkflowId(),
                        null,
                        savedWorkflow.getOnboardingStatus()
                );

        historyRepository.save(history);

        IdempotencyRecord idempotencyRecord = new IdempotencyRecord();

        idempotencyRecord.setIdempotencyKey(idempotencyKey);
        idempotencyRecord.setRequestHash(requestHash);
        idempotencyRecord.setWorkflowId(savedWorkflow.getWorkflowId());

        idempotencyRecordRepository.saveAndFlush(idempotencyRecord);

        return OnboardingWorkflowReqMapper
                .getOnboardingWorkflowResponse(savedWorkflow);
    }
}