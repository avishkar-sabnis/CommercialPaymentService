package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.client.OrganizationServiceClient;
import com.commercialcards.onboarding_orchestrator.domain.IdempotencyRecord;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflowHistory;
import com.commercialcards.onboarding_orchestrator.dto.*;
import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import com.commercialcards.onboarding_orchestrator.exception.*;
import com.commercialcards.onboarding_orchestrator.mapper.OnboardingWorkflowReqMapper;
import com.commercialcards.onboarding_orchestrator.repository.IdempotencyRecordRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowHistoryRepository;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowRepository;
import com.commercialcards.onboarding_orchestrator.repository.OutboxEventRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class OnboardingWorkflowService {
    private static final int MAX_PAGE_SIZE = 100;
    private final OnboardingWorkflowRepository onboardingWorkflowRepository;
    private final OnboardingWorkflowHistoryRepository historyRepository;
    private final OrganizationServiceClient organizationServiceClient;
    private final IdempotencyRecordRepository idempotencyRecordRepository;
    private final RequestHashService requestHashService;

    private final OnboardingCreationService onboardingCreationService;


    public OnboardingWorkflowService(OnboardingWorkflowRepository onboardingWorkflowRepository,
                                     OnboardingWorkflowHistoryRepository historyRepository,
                                     OrganizationServiceClient organizationServiceClient, IdempotencyRecordRepository idempotencyRecordRepository, RequestHashService requestHashService, OnboardingCreationService onboardingCreationService
    ) {
        this.onboardingWorkflowRepository = onboardingWorkflowRepository;
        this.historyRepository = historyRepository;
        this.organizationServiceClient = organizationServiceClient;
        this.idempotencyRecordRepository = idempotencyRecordRepository;
        this.requestHashService = requestHashService;
        this.onboardingCreationService = onboardingCreationService;
    }


    public IdempotentOnboardingResult saveOnboardingWorkflow(
            OnboardingWorkflowRequest request,
            String idempotencyKey) throws NoSuchAlgorithmException {
        String incomingHash = requestHashService.getRequestHash(request);   //checks hash of first onboarding request

        Optional<IdempotencyRecord> existing =
                idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey);       //checks if idempotency record exists taken as input from user

        if (existing.isPresent()) {
            return resolveExistingRequest(existing.get(), incomingHash);            //if idempotency key is present and matches with previous existing key
        }
        try {
            OnboardingWorkflowResponse response =
                    onboardingCreationService.createNewWorkflow(                //if idempotent key does not exists then create new workflow
                            request,
                            idempotencyKey,
                            incomingHash
                    );
            return new IdempotentOnboardingResult(response, false);

        } catch (DuplicateIdempotencyKeyException exception) {
            IdempotencyRecord winningRecord =
                    idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey)            //if idempotent key exists then find which between two requests gets priority and executes forst
                            .orElseThrow(() -> exception);

            return resolveExistingRequest(winningRecord, incomingHash);                     //resolve existing request
        }
    }

    private IdempotentOnboardingResult resolveExistingRequest(
            IdempotencyRecord existing,
            String incomingHash) {

        if (!existing.getRequestHash().equals(incomingHash)) {
            throw new IdempotencyKeyConflictException(
                    "Idempotency key reused with a different request payload"               //check hash of incoming second request and hash of existing first request
            );
        }

        OnboardingWorkflow existingWorkflow =                                           //find workflow associated with that key
                onboardingWorkflowRepository.findById(existing.getWorkflowId())
                        .orElseThrow(() ->
                                new OnboardingWorkflowNotFoundException(
                                        "Workflow associated with idempotency key not found"
                                ));

        OnboardingWorkflowResponse response =
                OnboardingWorkflowReqMapper
                        .getOnboardingWorkflowResponse(existingWorkflow);       //send back onboarding response wrapped with idempotency flag

        return new IdempotentOnboardingResult(response, true);
    }



    @Transactional(readOnly = true)
    public OnboardingWorkflowResponse findWorkflowById(UUID workflowId) {
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(findWorkflowOrThrow(workflowId));
    }

    @Transactional(readOnly = true)
    public Page<OnboardingWorkflowResponse> fetchAllWorkflows(int page, int size, OnboardingStatus status) {
        if (page < 0) throw new IllegalArgumentException("Page index cannot be negative");
        if (size < 1 || size > MAX_PAGE_SIZE) throw new IllegalArgumentException("Page size must be between 1 and " + MAX_PAGE_SIZE);
        Pageable pageable = PageRequest.of(page, size);
        Page<OnboardingWorkflow> result = status == null
                ? onboardingWorkflowRepository.findAll(pageable)
                : onboardingWorkflowRepository.findAllByOnboardingStatus(status, pageable);
        return result.map(OnboardingWorkflowReqMapper::getOnboardingWorkflowResponse);
    }

    @Transactional
    public OnboardingWorkflowResponse updateWorkflowStatus(UUID workflowId, OnboardingStatus newStatus) {
        OnboardingWorkflow workflow = findWorkflowOrThrow(workflowId);
        changeWorkflowStatus(workflow, newStatus);
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(workflow);
    }

    @Transactional
    public OnboardingWorkflowResponse updateStatusToValidatingCompany(UUID workflowId) {
        OnboardingWorkflow workflow = findWorkflowOrThrow(workflowId);
        changeWorkflowStatus(workflow, OnboardingStatus.VALIDATING_COMPANY);
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(workflow);
    }

    @Transactional
    public OnboardingWorkflowResponse isCompanyValid(UUID workflowId, boolean isCompanyValid) {
        OnboardingWorkflow workflow = findWorkflowOrThrow(workflowId);
        changeWorkflowStatus(workflow, isCompanyValid ? OnboardingStatus.PROCESSING : OnboardingStatus.COMPANY_INVALID);
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(workflow);
    }

    @Transactional
    public OnboardingWorkflowResponse validateCompanyWorkflow(UUID workflowId) {
        OnboardingWorkflow workflow = findWorkflowOrThrow(workflowId);
        validateCompanyWorkflowInternal(workflow);
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(workflow);
    }

    @Transactional(readOnly = true)
    public WorkflowFetchResponse fetchWorkflowStatus(UUID workflowId) {
        return OnboardingWorkflowReqMapper.getWorkflowFetchResponseMapper(findWorkflowOrThrow(workflowId));
    }

    @Transactional
    public OnboardingWorkflowResponse cancelWorkflow(UUID workflowId) {
        OnboardingWorkflow workflow = findWorkflowOrThrow(workflowId);
        changeWorkflowStatus(workflow, OnboardingStatus.CANCELLED);
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(workflow);
    }

    @Transactional(readOnly = true)
    public List<OnboardingWorkflowHistoryResponse> fetchWorkflowHistory(UUID workflowId) {
        if (!onboardingWorkflowRepository.existsById(workflowId))
            throw new OnboardingWorkflowNotFoundException("Workflow Does Not Exists");
        return historyRepository.findByWorkflowIdOrderByChangedAtAsc(workflowId).stream()
                .map(h -> new OnboardingWorkflowHistoryResponse(h.getHistoryId(), h.getWorkflowId(),
                        h.getPreviousStatus(), h.getNewStatus(), h.getChangedAt()))
                .toList();
    }

    private OnboardingWorkflow findWorkflowOrThrow(UUID workflowId) {
        return onboardingWorkflowRepository.findById(workflowId)
                .orElseThrow(() -> new OnboardingWorkflowNotFoundException("Workflow Does Not Exists"));
    }

    private void changeWorkflowStatus(OnboardingWorkflow workflow, OnboardingStatus next) {
        OnboardingStatus previous = workflow.getOnboardingStatus();
        workflow.transitionTo(next);
        historyRepository.save(new OnboardingWorkflowHistory(workflow.getWorkflowId(), previous, next));
    }

    private void recordStatusChange(OnboardingWorkflow workflow, OnboardingStatus previous, OnboardingStatus next) {
        historyRepository.save(new OnboardingWorkflowHistory(workflow.getWorkflowId(), previous, next));
    }

    @Transactional
    public OnboardingWorkflowResponse retryCompanyValidation(UUID workflowId) {

        OnboardingWorkflow workflow = onboardingWorkflowRepository.findById(workflowId)
                .orElseThrow(() -> new OnboardingWorkflowNotFoundException(
                        "Workflow not found: " + workflowId));

        if (workflow.getOnboardingStatus() != OnboardingStatus.RETRY_REQUIRED) {
            throw new InvalidOnboardingTransitionException(
                    "Retry is allowed only for workflows in RETRY_REQUIRED status");
        }

        validateCompanyWorkflowInternal(workflow);
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(workflow);
    }

    private void validateCompanyWorkflowInternal(OnboardingWorkflow workflow) {
        changeWorkflowStatus(workflow, OnboardingStatus.VALIDATING_COMPANY);
        try {
            OrganizationValidationResponse response =
                    organizationServiceClient.findCompanyById(workflow.getCompanyId());
            if (response.isValid()) {
                changeWorkflowStatus(workflow, OnboardingStatus.PROCESSING);
            } else {
                changeWorkflowStatus(workflow, OnboardingStatus.COMPANY_INVALID);
            }
        } catch (DownstreamServiceException | RestApiAccessException exception) {
            changeWorkflowStatus(workflow, OnboardingStatus.RETRY_REQUIRED);
        }
    }
}
