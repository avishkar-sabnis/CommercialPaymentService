package com.commercialcards.onboarding_orchestrator.dto;

import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;

import java.time.Instant;
import java.util.UUID;

public class OrganizationCompanyResponse {

    private UUID companyId;
    private String companyName;
    private String companyRegistrationNumber;
    private String country;
    private OnboardingStatus onboardingStatus;

    public OrganizationCompanyResponse() {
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
        return companyRegistrationNumber;
    }

    public void setCompanyRegistrationNumber(String companyRegistrationNumber) {
        this.companyRegistrationNumber = companyRegistrationNumber;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public OnboardingStatus getOnboardingStatus() {
        return onboardingStatus;
    }

    public void setOnboardingStatus(OnboardingStatus onboardingStatus) {
        this.onboardingStatus = onboardingStatus;
    }

    public OrganizationCompanyResponse(UUID companyId, String companyName, String companyRegistrationNumber, String country, OnboardingStatus onboardingStatus) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.companyRegistrationNumber = companyRegistrationNumber;
        this.country = country;
        this.onboardingStatus = onboardingStatus;
    }
}
