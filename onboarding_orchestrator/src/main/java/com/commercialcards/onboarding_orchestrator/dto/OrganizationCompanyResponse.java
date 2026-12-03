package com.commercialcards.onboarding_orchestrator.dto;

import com.commercialcards.onboarding_orchestrator.enums.OnboardingStatus;

import java.time.Instant;
import java.util.UUID;

public class OrganizationCompanyResponse {

    private UUID companyId;
    private String companyName;
    private String companyRegistrationNumber;
    private String companyCountry;
    private String companyStatus;
    private boolean valid;

    public OrganizationCompanyResponse(UUID companyId, String companyName, String companyRegistrationNumber, String companyCountry, String companyStatus, boolean valid) {
        this.companyId = companyId;
        this.companyName = companyName;
        this.companyRegistrationNumber = companyRegistrationNumber;
        this.companyCountry = companyCountry;
        this.companyStatus = companyStatus;
        this.valid = valid;
    }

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

    public String getCompanyCountry() {
        return companyCountry;
    }

    public void setCompanyCountry(String companyCountry) {
        this.companyCountry = companyCountry;
    }

    public String getCompanyStatus() {
        return companyStatus;
    }

    public void setCompanyStatus(String companyStatus) {
        this.companyStatus = companyStatus;
    }

    public boolean getValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }
}
