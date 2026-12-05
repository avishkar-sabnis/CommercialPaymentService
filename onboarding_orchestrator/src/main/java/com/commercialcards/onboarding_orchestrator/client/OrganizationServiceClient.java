package com.commercialcards.onboarding_orchestrator.client;

import com.commercialcards.onboarding_orchestrator.dto.OrganizationCompanyResponse;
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
        OrganizationCompanyResponse company = restClient.get()
                .uri("/api/v1/companies/{companyId}", companyId)
                .retrieve()
                .body(OrganizationCompanyResponse.class);
        /*
        Dummy Company Response
        * {
              "companyId": "123",
              "companyName": "ABC Technologies",
              "companyRegistrationNumber": "REG12345",
              "companyCountry": "IN",
              "companyStatus": "ACTIVE"
            }
        *
        * */


        OrganizationValidationResponse response =
                new OrganizationValidationResponse();

        response.setCompanyId(company.getCompanyId());
        response.setCompanyName(company.getCompanyName());
        response.setRegistrationNumber(
                company.getCompanyRegistrationNumber());
        response.setCountry(company.getCompanyCountry());
        response.setValid("ACTIVE".equals(company.getCompanyStatus()));     //set company status to active if company status is valid
        response.setOnboardingStatus(company.getCompanyStatus());

        return response;

    }
}
