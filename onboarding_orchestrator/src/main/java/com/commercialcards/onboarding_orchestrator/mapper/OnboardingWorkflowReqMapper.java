package com.commercialcards.onboarding_orchestrator.mapper;

import com.commercialcards.onboarding_orchestrator.domain.OnboardingWorkflow;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowResponse;
import com.commercialcards.onboarding_orchestrator.dto.WorkflowFetchResponse;

public class OnboardingWorkflowReqMapper {

    public static OnboardingWorkflowResponse getOnboardingWorkflowResponse(OnboardingWorkflow onboardingWorkflow){

        OnboardingWorkflowResponse onboardingWorkflowResponse = new OnboardingWorkflowResponse();
        onboardingWorkflowResponse.setOnboardingStatus(onboardingWorkflow.getOnboardingStatus());
        onboardingWorkflowResponse.setCreatedDate(onboardingWorkflow.getCreatedDate());
        onboardingWorkflowResponse.setUpdatedDate(onboardingWorkflow.getUpdatedDate());
        onboardingWorkflowResponse.setWorkflowId(onboardingWorkflow.getWorkflowId());
        onboardingWorkflowResponse.setCompanyName(
                onboardingWorkflow.getCompanyName());

        onboardingWorkflowResponse.setCompanyRegistrationNumber(
                onboardingWorkflow.getCompanyRegistrationNumber());

        onboardingWorkflowResponse.setCountry(
                onboardingWorkflow.getCountry());
        onboardingWorkflowResponse.setCompanyId(onboardingWorkflow.getCompanyId());
        
        return onboardingWorkflowResponse;
    }
    public static OnboardingWorkflow getOnboardingWorkflowRequest(OnboardingWorkflowRequest onboardingWorkflowRequest){

        OnboardingWorkflow onboardingWorkflows= new OnboardingWorkflow();
        onboardingWorkflows.setCompanyName(
                onboardingWorkflowRequest.getCompanyName());
        onboardingWorkflows.setCountry(
                onboardingWorkflowRequest.getCountry());
        onboardingWorkflows.setCompanyRegistrationNumber(onboardingWorkflowRequest.getCompanyRegistrationNumber());
        onboardingWorkflows.setCompanyId(onboardingWorkflowRequest.getCompanyId());

        return onboardingWorkflows;
    }
    public static OnboardingWorkflow getOnboardingWorkflowFromResponse(OnboardingWorkflowResponse onboardingWorkflowRequest){

        OnboardingWorkflow onboardingWorkflows= new OnboardingWorkflow();
        onboardingWorkflows.setCompanyName(
                onboardingWorkflowRequest.getCompanyName());
        onboardingWorkflows.setCountry(
                onboardingWorkflowRequest.getCountry());
        onboardingWorkflows.setCompanyRegistrationNumber(onboardingWorkflowRequest.getCompanyRegistrationNumber());
        onboardingWorkflows.setCompanyId(onboardingWorkflowRequest.getCompanyId());

        return onboardingWorkflows;
    }

    public static WorkflowFetchResponse getWorkflowFetchResponseMapper(OnboardingWorkflow onboardingWorkflow){

        WorkflowFetchResponse workflowFetchResponse = new WorkflowFetchResponse();
        workflowFetchResponse.setOnboardingStatus(onboardingWorkflow.getOnboardingStatus());
        workflowFetchResponse.setUpdatedDate(onboardingWorkflow.getUpdatedDate());
        workflowFetchResponse.setWorkflowId(onboardingWorkflow.getWorkflowId());

        return workflowFetchResponse;
    }

}
