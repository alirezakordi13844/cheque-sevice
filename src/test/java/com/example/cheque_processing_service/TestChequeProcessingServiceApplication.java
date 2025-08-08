package com.example.cheque_processing_service;

import org.springframework.boot.SpringApplication;

public class TestChequeProcessingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.from(ChequeProcessingServiceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
