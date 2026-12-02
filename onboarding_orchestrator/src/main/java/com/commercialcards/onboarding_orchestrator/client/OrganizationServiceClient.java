package com.commercialcards.onboarding_orchestrator.client;

import com.commercialcards.onboarding_orchestrator.dto.OrganizationValidationResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class OrganizationServiceClient {

    RestClient restClient;

    public OrganizationServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public OrganizationValidationResponse findCompanyById(UUID companyId){
        return restClient.get().uri("/api/v1/companies/{companyId}",companyId)
                .retrieve().body(OrganizationValidationResponse.class);

    }
}
