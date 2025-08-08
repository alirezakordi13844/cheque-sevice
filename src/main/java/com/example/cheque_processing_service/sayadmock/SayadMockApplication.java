package com.example.cheque_processing_service.sayadmock;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(
        exclude = {
                org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration.class
        }
)
public class SayadMockApplication {
    public static void main(String[] args) {
        SpringApplication.run(SayadMockApplication.class, args);
    }
}
