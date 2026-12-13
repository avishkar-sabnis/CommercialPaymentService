package com.commercialcards.onboarding_orchestrator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalHandlerException {

    @ExceptionHandler(InvalidOnboardingTransitionException.class)
    public ResponseEntity<InvalidOnboardingTransitionException> invalidOnboardingTransitionException(InvalidOnboardingTransitionException onboardingTransitionException){
        return new ResponseEntity<>(onboardingTransitionException, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(OnboardingWorkflowNotFoundException.class)
    public ResponseEntity<OnboardingWorkflowNotFoundException> onboardingWorkflowNotFoundExceptionResponseEntity(OnboardingWorkflowNotFoundException onboardingTransitionException){
        return new ResponseEntity<>(onboardingTransitionException, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(OnboardingWorkflowValidationException.class)
    public ResponseEntity<OnboardingWorkflowValidationException> onboardingWorkflowValidationExceptionResponseEntity(OnboardingWorkflowValidationException onboardingWorkflowValidationException){
        return new ResponseEntity<>(onboardingWorkflowValidationException,HttpStatus.NOT_FOUND);
    }
    @ExceptionHandler(CompanyDoesNotExistsException.class)
    public ResponseEntity<CompanyDoesNotExistsException> onboardingWorkflowValidationExceptionResponseEntity(CompanyDoesNotExistsException companyDoesNotExistsException){
        return new ResponseEntity<>(companyDoesNotExistsException, HttpStatusCode.valueOf(404));
    }
    @ExceptionHandler(DownstreamServiceException.class)
    public ResponseEntity<DownstreamServiceException> downstreamServiceExceptionResponseEntity(DownstreamServiceException downstreamServiceException){
        return new ResponseEntity<>(downstreamServiceException, HttpStatus.BAD_GATEWAY);
    }
    @ExceptionHandler(RestApiAccessException.class)
    public ResponseEntity<RestApiAccessException> restApiAccessExceptionResponseEntity(RestApiAccessException restApiAccessException){
        return new ResponseEntity<>(restApiAccessException, HttpStatus.SERVICE_UNAVAILABLE);
    }
    @ExceptionHandler(IdempotencyKeyConflictException.class)
    public ResponseEntity<IdempotencyKeyConflictException> idempotencyKeyConflictExceptionResponseEntity(IdempotencyKeyConflictException idempotencyKeyConflictException){
        return new ResponseEntity<>(idempotencyKeyConflictException, HttpStatus.CONFLICT);
    }

}
