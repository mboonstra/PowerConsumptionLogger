package com.example.powerconsumption;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.integration.annotation.IntegrationComponentScan;
import org.springframework.integration.config.EnableIntegration;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableIntegration
@IntegrationComponentScan
@EnableScheduling
public class PowerConsumptionLoggerApplication {

	public static void main(String[] args) {
		SpringApplication.run(PowerConsumptionLoggerApplication.class, args);
	}

}
