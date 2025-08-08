// src/main/java/com/example/cheque_processing_service/client/SayadClient.java
package com.example.cheque_processing_service.client;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Map;

@Component
public class SayadClient {

    private static final String DEFAULT_REGISTER_URL = "http://localhost:8081/sayad/register";
    private static final String DEFAULT_PRESENT_URL  = "http://localhost:8081/sayad/present";

    private final RestTemplate restTemplate;

    public SayadClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    public void registerCheque(String number, BigDecimal amount) {
        Map<String, Object> body = Map.of(
                "number", number,
                "amount", amount
        );
        restTemplate.exchange(
                DEFAULT_REGISTER_URL,
                HttpMethod.POST,
                new HttpEntity<>(body),
                Void.class
        );
    }

    public void presentCheque(long id) {
        Map<String, Object> body = Map.of("id", id);
        restTemplate.exchange(
                DEFAULT_PRESENT_URL,
                HttpMethod.POST,
                new HttpEntity<>(body),
                Void.class
        );
    }
}
