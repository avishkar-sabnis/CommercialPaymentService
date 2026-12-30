package com.commercialcards.onboarding_orchestrator.service;

import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class OutboxRetryPolicy {


    public Instant calculateNextAttemptAt(int retryCount){
        retryCount = Math.max(retryCount, 1);
        double delay = Math.min(5*Math.pow(2,(retryCount-1)),300);
        return Instant.now().plusSeconds((long) delay);
    }

}
