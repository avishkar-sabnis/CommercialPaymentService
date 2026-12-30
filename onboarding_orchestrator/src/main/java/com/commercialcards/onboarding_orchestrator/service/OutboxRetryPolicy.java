package com.commercialcards.onboarding_orchestrator.service;

import java.time.Instant;

public class OutboxRetryPolicy {


    public Instant calculateNextAttemptAt(int retryCount){
        double delay = Math.min(5*Math.pow(2,(retryCount-1)),300);
        return Instant.now().plusSeconds((long) delay);
    }

}
