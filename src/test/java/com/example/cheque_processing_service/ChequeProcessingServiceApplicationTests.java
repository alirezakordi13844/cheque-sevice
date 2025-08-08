package com.example.cheque_processing_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChequeProcessingServiceApplicationTests {

	@Autowired
	private TestRestTemplate restTemplate;

	@Test
	void tokenEndpointShouldReturnJwt() {
		ResponseEntity<String> response = restTemplate.getForEntity("/token", String.class);
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(response.getBody()).isNotBlank();
	}

	@Test
	void protectedEndpointWithoutAuthShouldReturnUnauthorized() {
		ResponseEntity<String> response = restTemplate.postForEntity("/api/cheques", null, String.class);
		assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
	}
}
