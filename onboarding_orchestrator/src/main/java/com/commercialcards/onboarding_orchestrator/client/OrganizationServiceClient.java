package com.commercialcards.onboarding_orchestrator.client;

import com.commercialcards.onboarding_orchestrator.dto.OrganizationCompanyResponse;
import com.commercialcards.onboarding_orchestrator.dto.OrganizationValidationResponse;
import com.commercialcards.onboarding_orchestrator.exception.CompanyDoesNotExistsException;
import com.commercialcards.onboarding_orchestrator.exception.DownstreamServiceException;
import com.commercialcards.onboarding_orchestrator.exception.OnboardingWorkflowValidationException;
import com.commercialcards.onboarding_orchestrator.exception.RestApiAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.UUID;

@Component
public class OrganizationServiceClient {

    private final RestClient restClient;

    public OrganizationServiceClient(RestClient restClient) {
        this.restClient = restClient;
    }

    public OrganizationValidationResponse findCompanyById(UUID companyId) {
        try {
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
            if (company == null)
                throw new OnboardingWorkflowValidationException("Response is NULL");
            return getOrganizationValidationResponse(company);
        }  catch (HttpServerErrorException e) {
            throw new DownstreamServiceException(
                    "Organization Service returned HTTP 5xx", e);
        } catch(ResourceAccessException resourceAccessException){
            throw new RestApiAccessException(
                    "Rest Service Unavailable", resourceAccessException);
        } catch (HttpClientErrorException httpClientErrorException){
            throw new CompanyDoesNotExistsException(
                    "Company Does not exists", httpClientErrorException);
        }

    }

    private static OrganizationValidationResponse getOrganizationValidationResponse(OrganizationCompanyResponse company) {
        OrganizationValidationResponse response = new OrganizationValidationResponse();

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
