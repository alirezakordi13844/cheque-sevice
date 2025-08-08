package com.example.cheque_processing_service.client;

import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Component
public class SayadClient {
    private final RestTemplate restTemplate;
    private final SayadProperties properties;

    public SayadClient(RestTemplateBuilder restTemplateBuilder,
                       SayadProperties properties) {
        this.restTemplate = restTemplateBuilder.build();
        this.properties = properties;
    }

    /**
     * Registers a new cheque in the SAYAD system.
     */
    public void registerCheque(String number, BigDecimal amount) {
        // Prepare payload
        Map<String, Object> payload = new HashMap<>();
        payload.put("number", number);
        payload.put("amount", amount);

        // POST to SAYAD register endpoint
        restTemplate.postForEntity(
                properties.getRegisterUrl(),
                payload,
                Map.class
        );
    }

    /**
     * Presents an existing cheque for payment in the SAYAD system.
     */
    public void presentCheque(Long chequeId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("chequeId", chequeId);

        restTemplate.postForEntity(
                properties.getPresentUrl(),
                payload,
                Map.class
        );
    }
}