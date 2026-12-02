package com.commercialcards.onboarding_orchestrator.client;

import com.commercialcards.onboarding_orchestrator.dto.OrganizationValidationResponse;
import org.springframework.web.client.RestClient;

import java.util.UUID;

public class OrganizationServiceClient {

    RestClient restClient;

    public OrganizationServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public OrganizationValidationResponse findCompanyById(UUID companyId){
        return restClient.get().uri("/companies/{companyId}")
                .retrieve().body(OrganizationValidationResponse.class);

    }
}
