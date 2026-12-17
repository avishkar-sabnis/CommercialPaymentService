package com.commercialcards.onboarding_orchestrator;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class OnboardingOrchestratorApplication {

	public static void main(String[] args) {
		SpringApplication.run(OnboardingOrchestratorApplication.class, args);
	}

}
