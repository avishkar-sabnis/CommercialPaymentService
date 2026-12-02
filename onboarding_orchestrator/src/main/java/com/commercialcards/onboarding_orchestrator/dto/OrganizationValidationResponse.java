package com.commercialcards.onboarding_orchestrator.dto;

import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;
import java.util.UUID;

public class OrganizationValidationResponse {


    private UUID companyId;
    private String companyName;
    private String registrationNumber;
    private String country;
    private String onboardingStatus;
    private boolean valid;

    public OrganizationValidationResponse() {
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public void setCompanyId(UUID companyId) {
        this.companyId = companyId;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCompanyRegistrationNumber() {
        return registrationNumber;
    }

    public void setCompanyRegistrationNumber(String registrationNumber) {
        this.registrationNumber = registrationNumber;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getOnboardingStatus() {
        return onboardingStatus;
    }

    public void setOnboardingStatus(String onboardingStatus) {
        this.onboardingStatus = onboardingStatus;
    }

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public OrganizationValidationResponse(UUID companyId, String companyName, String registrationNumber,
                                          String country, String onboardingStatus, boolean valid) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.registrationNumber = registrationNumber;
        this.country = country;
        this.onboardingStatus = onboardingStatus;
        this.valid = valid;
    }
}
