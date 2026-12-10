package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.dto.OnboardingWorkflowRequest;
import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.tomcat.util.net.openssl.ciphers.Encryption;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class RequestHashService {

        public String getRequestHash(OnboardingWorkflowRequest onboardingWorkflowRequest) throws NoSuchAlgorithmException {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            String idempotencyKey = HexFormat.of().formatHex(sha.equals(onboardingWorkflowRequest));
            return idempotencyKey;
        }

}
