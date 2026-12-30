package com.commercialcards.onboarding_orchestrator.service;

import java.time.Instant;

public class OutboxRetryPolicy {


    Instant calculateNextAttemptAt(int retryCount){
        int delay = Math.min(5*2^(retryCount-1),300);
        return Instant.now().plusSeconds(delay);
    }

}
