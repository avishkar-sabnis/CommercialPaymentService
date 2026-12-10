package com.commercialcards.onboarding_orchestrator.service;

import com.commercialcards.onboarding_orchestrator.domain.IdempotencyRecord;
import com.commercialcards.onboarding_orchestrator.repository.IdempotencyRecordRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class IdempotencyService {

    IdempotencyRecordRepository idempotencyRecordRepository;

    public IdempotencyService(IdempotencyRecordRepository idempotencyRecordRepository) {
        this.idempotencyRecordRepository = idempotencyRecordRepository;
    }

    public Optional<IdempotencyRecord> getIdempotencyKey(String idempotencyKey){
        return idempotencyRecordRepository.findByIdempotencyKey(idempotencyKey);
    }

}
