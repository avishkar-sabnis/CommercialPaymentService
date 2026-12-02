package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.dto.WorkflowFetchResponse;
import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import com.commercialcards.onboarding_orchestrator.exception.OnboardingWorkflowNotFoundException;
import com.commercialcards.onboarding_orchestrator.mapper.OnboardingWorkflowReqMapper;
import com.commercialcards.onboarding_orchestrator.repository.OnboardingWorkflowRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;
import java.util.UUID;

@Service
public class OnboardingWorkflowService {

    private final OnboardingWorkflowRepository onboardingWorkflowRepository;
    private final OnboardingWorkflow onboardingWorkflow;

    public OnboardingWorkflowService(OnboardingWorkflowRepository onboardingWorkflowRepository, OnboardingWorkflow onboardingWorkflow) {
        this.onboardingWorkflowRepository = onboardingWorkflowRepository;
        this.onboardingWorkflow = onboardingWorkflow;
    }

    @Transactional
    public OnboardingWorkflowResponse saveOnboardingWorkflow(OnboardingWorkflowRequest onboardingWorkflowRequest) {
        OnboardingWorkflow onboardingWorkflows= OnboardingWorkflowReqMapper.getOnboardingWorkflowRequest(onboardingWorkflowRequest);
        OnboardingWorkflow onboardingWorkflow1 = onboardingWorkflowRepository.save(onboardingWorkflows);
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(onboardingWorkflow1);
    }

    @Transactional(readOnly = true)
    public OnboardingWorkflowResponse findWorkflowById(UUID workflowId) {

        Optional<OnboardingWorkflow> workflow = onboardingWorkflowRepository.findById(workflowId);
        if(workflow.isPresent()) {
            OnboardingWorkflow workflow1 = workflow.get();
            return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(workflow1);
        } else
            throw new OnboardingWorkflowNotFoundException("Workflow Does Not Exists");

    }

    @Transactional
    public OnboardingWorkflowResponse updateWorkflowStatus(UUID workflowId, OnboardingStatus newStatus) {

        Optional<OnboardingWorkflow> workflow = onboardingWorkflowRepository.findById(workflowId);
        if(workflow.isPresent()){
            workflow.get().transitionTo(newStatus);
        }else{
            throw new OnboardingWorkflowNotFoundException("Workflow Does Not Exists");
        }
        OnboardingWorkflow savedWorkflow = onboardingWorkflowRepository.save(workflow.get());
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(savedWorkflow);
    }

    @Transactional
    public OnboardingWorkflowResponse updateStatusToValidatingCompany(UUID workflowId) {

        Optional<OnboardingWorkflow> workflow = onboardingWorkflowRepository.findById(workflowId);
        if(workflow.isPresent()){
            workflow.get().transitionTo(OnboardingStatus.VALIDATING_COMPANY);
        }else{
            throw new OnboardingWorkflowNotFoundException("Workflow Does Not Exists");
        }
        OnboardingWorkflow savedWorkflow = onboardingWorkflowRepository.save(workflow.get());
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(savedWorkflow);
    }

    @Transactional
    public OnboardingWorkflowResponse isCompanyValid(
            UUID workflowId, boolean isCompanyValid) {
        Optional<OnboardingWorkflow> workflow =
                onboardingWorkflowRepository.findById(workflowId);
        if (workflow.isEmpty()) {
            throw new OnboardingWorkflowNotFoundException(
                    "Workflow Does Not Exists");
        }
        if (isCompanyValid) {
            workflow.get().transitionTo(OnboardingStatus.PROCESSING);
        } else {
            workflow.get().transitionTo(OnboardingStatus.COMPANY_INVALID);
        }

        OnboardingWorkflow savedWorkflow =
                onboardingWorkflowRepository.save(workflow.get());
        return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(savedWorkflow);
    }

    @Transactional
    public OnboardingWorkflowResponse validateCompanyWorkflow(UUID workflowId){
        Optional<OnboardingWorkflow> workflow =
                onboardingWorkflowRepository.findById(workflowId);
        if(workflow.isPresent()) {
            OnboardingWorkflowResponse onboardingWorkflowResponse = updateStatusToValidatingCompany(workflowId);
            boolean isValid =
                    onboardingWorkflowResponse.getCompanyRegistrationNumber().length() >= 5;
            return isCompanyValid(workflowId, isValid);
        }
        else
            throw new OnboardingWorkflowNotFoundException("workflow does not exist");
    }

    @Transactional(readOnly = true)
    public WorkflowFetchResponse fetchWorkflowStatus(UUID workflowId) {

        Optional<OnboardingWorkflow> byId = onboardingWorkflowRepository.findById(workflowId);
        if(byId.isPresent()){
            return OnboardingWorkflowReqMapper.getWorkflowFetchResponseMapper(byId.get());
        }else
            throw new OnboardingWorkflowNotFoundException("workflow not found");
    }

    public OnboardingWorkflowResponse cancelWorkflow(UUID workflowId) {

        Optional<OnboardingWorkflow> cancelId = onboardingWorkflowRepository.findById(workflowId);
        if(cancelId.isPresent()){
            if(cancelId.get().getOnboardingStatus()!=OnboardingStatus.ONBOARDED ||
                    cancelId.get().getOnboardingStatus()!=OnboardingStatus.FAILED ||
                    cancelId.get().getOnboardingStatus()!=OnboardingStatus.COMPANY_INVALID ||
                    cancelId.get().getOnboardingStatus()!=OnboardingStatus.CANCELLED) {
                onboardingWorkflow.transitionTo(OnboardingStatus.CANCELLED);
            }
            else
                throw new OnboardingWorkflowNotFoundException("Workflow Trasnition is incorrect");

            return OnboardingWorkflowReqMapper.getOnboardingWorkflowResponse(cancelId.get());
        }else
            throw new OnboardingWorkflowNotFoundException("workflow not found");


    }
}
