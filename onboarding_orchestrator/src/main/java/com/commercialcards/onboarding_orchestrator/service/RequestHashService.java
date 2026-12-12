package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class RequestHashService {

        public String getRequestHash(OnboardingWorkflowRequest onboardingWorkflowRequest) throws NoSuchAlgorithmException {
            String canonicalRequest = String.join("|",
                    onboardingWorkflowRequest.getCompanyId().toString(),
                    onboardingWorkflowRequest.getCompanyName(),
                    onboardingWorkflowRequest.getCompanyRegistrationNumber(),
                    onboardingWorkflowRequest.getCountry()
            );

            MessageDigest sha = MessageDigest.getInstance("SHA-256");

            byte[] hash = sha.digest(
                    canonicalRequest.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);
        }

}
