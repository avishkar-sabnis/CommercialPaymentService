package com.commercialcards.onboarding_orchestrator.controller;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.dto.WorkflowFetchResponse;
import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import com.commercialcards.onboarding_orchestrator.service.OnboardingWorkflowService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/onboarding")
public class OnboardingWorkflowController {

    private final OnboardingWorkflowService onboardingWorkflowService;

    public OnboardingWorkflowController(OnboardingWorkflowService onboardingWorkflowService) {
        this.onboardingWorkflowService = onboardingWorkflowService;
    }

    @PostMapping("/saveWorkflow")
    ResponseEntity<OnboardingWorkflowResponse> saveOnboardingWorkflow(@Valid @RequestBody OnboardingWorkflowRequest onboardingWorkflowRequest){

        OnboardingWorkflowResponse workflow = onboardingWorkflowService.saveOnboardingWorkflow(onboardingWorkflowRequest);
        return new ResponseEntity<>(workflow,HttpStatus.CREATED);

    }
    @GetMapping("/findWorkflowById/{onboardingWorkflow}")
    ResponseEntity<OnboardingWorkflowResponse> findWorkflowById(@PathVariable UUID onboardingWorkflow){
        OnboardingWorkflowResponse workflow = onboardingWorkflowService.findWorkflowById(onboardingWorkflow);
        return new ResponseEntity<>(workflow,HttpStatus.OK);
    }

    @PatchMapping("/updateWorkflow")
    public ResponseEntity<OnboardingWorkflowResponse> updateOnboardingWorkflowResponse(@RequestParam UUID workflowId
            ,@RequestParam OnboardingStatus newStatus){

        OnboardingWorkflowResponse updatedWorkflowResponse = onboardingWorkflowService.updateWorkflowStatus(workflowId,newStatus);
        return new ResponseEntity<>(updatedWorkflowResponse, HttpStatus.OK);

    }

    @PatchMapping("/validateCompany")
    public ResponseEntity<OnboardingWorkflowResponse> validateCompany(@RequestParam UUID workflowId){
        OnboardingWorkflowResponse updatedWorkflowResponse = onboardingWorkflowService.updateStatusToValidatingCompany(workflowId);
        return new ResponseEntity<>(updatedWorkflowResponse, HttpStatus.OK);
    }

    @PatchMapping("/completeCompanyValidation")
    public ResponseEntity<OnboardingWorkflowResponse> completeCompanyValidation(@RequestParam UUID workflowId,
                                                                                @RequestParam boolean isCompanyValid){
        OnboardingWorkflowResponse updatedWorkflowResponse = onboardingWorkflowService.isCompanyValid(workflowId,isCompanyValid);
        return new ResponseEntity<>(updatedWorkflowResponse, HttpStatus.OK);

    }

    @PatchMapping("/validateCompanyWorkflow")
    public ResponseEntity<OnboardingWorkflowResponse> checkIfCompanyIsValid(@RequestParam UUID workflowId){
        OnboardingWorkflowResponse updatedWorkflowResponse = onboardingWorkflowService.validateCompanyWorkflow(workflowId);
        return new ResponseEntity<>(updatedWorkflowResponse, HttpStatus.OK);
    }

    @GetMapping("/{workflowId}/status")
    public ResponseEntity<WorkflowFetchResponse> fetchWorkflowStatus(@PathVariable UUID workflowId){
        WorkflowFetchResponse updatedWorkflowResponse = onboardingWorkflowService.fetchWorkflowStatus(workflowId);
        return new ResponseEntity<>(updatedWorkflowResponse, HttpStatus.OK);
    }

    @PatchMapping("/{workflowId}/cancel")
    public ResponseEntity<OnboardingWorkflowResponse> cancelWorkflow(@RequestParam UUID workflowId){
        OnboardingWorkflowResponse cancelledWorkflow = onboardingWorkflowService.cancelWorkflow(workflowId);
        return new ResponseEntity<>(cancelledWorkflow, HttpStatus.OK);
    }

}
