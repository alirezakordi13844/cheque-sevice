package com.example.cheque_processing_service;

import com.example.cheque_processing_service.model.entity.Account;
import com.example.cheque_processing_service.model.entity.AccountStatus;
import com.example.cheque_processing_service.repository.AccountRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.math.BigDecimal;

@SpringBootApplication(scanBasePackages = "com.example.cheque_processing_service")
public class ChequeProcessingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ChequeProcessingServiceApplication.class, args);
	}

	@Bean
	CommandLineRunner runner(AccountRepository accountRepository) {
		return args -> {
			Account account = new Account();
			account.setBalance(new BigDecimal("1000000"));
			account.setStatus(AccountStatus.ACTIVE);
			accountRepository.save(account);

			System.out.println(" Test account saved with ID: " + account.getId());
		};
	}
	}