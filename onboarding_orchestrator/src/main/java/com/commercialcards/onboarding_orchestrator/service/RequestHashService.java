package com.commercialcards.onboarding_orchestrator.service;

import org.apache.commons.lang3.builder.HashCodeBuilder;
import org.apache.tomcat.util.net.openssl.ciphers.Encryption;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

@Service
public class RequestHashService {

        public String getRequestHash(String idempotencyKey) throws NoSuchAlgorithmException {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            idempotencyKey = HexFormat.of().formatHex(sha.digest("sample".getBytes(StandardCharsets.UTF_8)));
            return idempotencyKey;
        }

}
