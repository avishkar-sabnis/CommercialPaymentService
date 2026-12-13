package com.commercialcards.onboarding_orchestrator.controller;

import com.commercialcards.onboarding_orchestrator.dto.*;
import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import com.commercialcards.onboarding_orchestrator.service.OnboardingWorkflowService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.NoSuchAlgorithmException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/onboarding")
public class OnboardingWorkflowController {
    private final OnboardingWorkflowService onboardingWorkflowService;

    public OnboardingWorkflowController(OnboardingWorkflowService onboardingWorkflowService) {
        this.onboardingWorkflowService = onboardingWorkflowService;
    }

    @PostMapping("/saveWorkflow")
    ResponseEntity<OnboardingWorkflowResponse> saveOnboardingWorkflow(@Valid @RequestBody OnboardingWorkflowRequest request,
                                                                      @RequestHeader("Idempotency-Key") String idempotencyKey) throws NoSuchAlgorithmException {

        IdempotentOnboardingResult idempotentOnboardingResult = onboardingWorkflowService.saveOnboardingWorkflow(request, idempotencyKey);
        HttpStatus status = idempotentOnboardingResult.isIdempotent()
                ? HttpStatus.OK
                : HttpStatus.CREATED;
        return ResponseEntity.status(status).body(idempotentOnboardingResult.onboardingWorkflowResponse());
    }

    @GetMapping("/findWorkflowById/{onboardingWorkflow}")
    ResponseEntity<OnboardingWorkflowResponse> findWorkflowById(@PathVariable UUID onboardingWorkflow) {
        return new ResponseEntity<>(onboardingWorkflowService.findWorkflowById(onboardingWorkflow), HttpStatus.OK);
    }

    @GetMapping("/workflows")
    public ResponseEntity<Page<OnboardingWorkflowResponse>> fetchAllWorkflows(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) OnboardingStatus status) {
        return ResponseEntity.ok(onboardingWorkflowService.fetchAllWorkflows(page, size, status));
    }

    @PatchMapping("/updateWorkflow")
    public ResponseEntity<OnboardingWorkflowResponse> updateOnboardingWorkflowResponse(
            @RequestParam UUID workflowId, @RequestParam OnboardingStatus newStatus) {
        return new ResponseEntity<>(onboardingWorkflowService.updateWorkflowStatus(workflowId, newStatus), HttpStatus.OK);
    }

    @PatchMapping("/validateCompany")
    public ResponseEntity<OnboardingWorkflowResponse> validateCompany(@RequestParam UUID workflowId) {
        return new ResponseEntity<>(onboardingWorkflowService.updateStatusToValidatingCompany(workflowId), HttpStatus.OK);
    }

    @PatchMapping("/completeCompanyValidation")
    public ResponseEntity<OnboardingWorkflowResponse> completeCompanyValidation(
            @RequestParam UUID workflowId, @RequestParam boolean isCompanyValid) {
        return new ResponseEntity<>(onboardingWorkflowService.isCompanyValid(workflowId, isCompanyValid), HttpStatus.OK);
    }

    @PatchMapping("/validateCompanyWorkflow")
    public ResponseEntity<OnboardingWorkflowResponse> checkIfCompanyIsValid(@RequestParam UUID workflowId) {
        return new ResponseEntity<>(onboardingWorkflowService.validateCompanyWorkflow(workflowId), HttpStatus.OK);
    }

    @GetMapping("/{workflowId}/status")
    public ResponseEntity<WorkflowFetchResponse> fetchWorkflowStatus(@PathVariable UUID workflowId) {
        return new ResponseEntity<>(onboardingWorkflowService.fetchWorkflowStatus(workflowId), HttpStatus.OK);
    }

    @PatchMapping("/{workflowId}/cancel")
    public ResponseEntity<OnboardingWorkflowResponse> cancelWorkflow(@PathVariable UUID workflowId) {
        return new ResponseEntity<>(onboardingWorkflowService.cancelWorkflow(workflowId), HttpStatus.OK);
    }

    @GetMapping("/{workflowId}/history")
    public ResponseEntity<List<OnboardingWorkflowHistoryResponse>> fetchWorkflowHistory(@PathVariable UUID workflowId) {
        return ResponseEntity.ok(onboardingWorkflowService.fetchWorkflowHistory(workflowId));
    }

    @PatchMapping("/{workflowId}/retry-validation")
    public ResponseEntity<OnboardingWorkflowResponse> retryValidation(@PathVariable UUID workflowId) {
        return new ResponseEntity<>(onboardingWorkflowService.retryCompanyValidation(workflowId), HttpStatus.OK);
    }
}
