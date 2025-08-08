package com.example.cheque_processing_service.integration;

import com.example.cheque_processing_service.client.SayadClient;
import com.example.cheque_processing_service.dto.ChequeRequest;
import com.example.cheque_processing_service.model.entity.Account;
import com.example.cheque_processing_service.model.entity.AccountStatus;
import com.example.cheque_processing_service.repository.AccountRepository;
import com.example.cheque_processing_service.repository.BounceRecordRepository;
import com.example.cheque_processing_service.repository.ChequeRepository;
import com.example.cheque_processing_service.security.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doNothing;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ChequeIntegrationTest {

    @LocalServerPort
    int port;

    @Autowired TestRestTemplate rest;
    @Autowired AccountRepository accRepo;
    @Autowired ChequeRepository chqRepo;
    @Autowired BounceRecordRepository bounceRepo;
    @Autowired JwtUtil jwt;

    @MockBean SayadClient sayadClient;

    String url;

    @BeforeEach
    void init() {
        url = "http://localhost:" + port + "/api/cheques";

        bounceRepo.deleteAll();
        chqRepo.deleteAll();
        accRepo.deleteAll();

        accRepo.save(Account.builder()
                .balance(BigDecimal.valueOf(200_000))
                .status(AccountStatus.ACTIVE)
                .build());

        doNothing().when(sayadClient)
                .registerCheque(org.mockito.ArgumentMatchers.anyString(),
                        org.mockito.ArgumentMatchers.any(BigDecimal.class));

        doNothing().when(sayadClient)
                .presentCheque(org.mockito.ArgumentMatchers.anyLong());
    }


    private HttpHeaders headers() {
        HttpHeaders h = new HttpHeaders();
        h.setContentType(MediaType.APPLICATION_JSON);
        h.setBearerAuth(jwt.generateToken("teller1", "ROLE_TELLER"));
        return h;
    }

    @Test
    void happyPath() {
        Account drawer = accRepo.findAll().get(0);

        // Issue
        ChequeRequest req = new ChequeRequest(drawer.getId(), "YT-2025-1", BigDecimal.valueOf(100_000));
        ResponseEntity<String> resp = rest.exchange(
                url, HttpMethod.POST, new HttpEntity<>(req, headers()), String.class);
        assertThat(resp.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        Long id = chqRepo.findAll().get(0).getId();

        // Present
        ResponseEntity<String> pay = rest.exchange(
                url + "/" + id + "/present",
                HttpMethod.POST,
                new HttpEntity<>(headers()),
                String.class);

        assertThat(pay.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(pay.getBody()).contains("PAID");
    }

    @Test
    void threeBounces_blocksAccount() {
        Account drawer = accRepo.findAll().get(0);

        // Issue 3 cheques
        for (int i = 1; i <= 3; i++) {
            ChequeRequest req = new ChequeRequest(
                    drawer.getId(), "YT-2025-" + i, BigDecimal.valueOf(50_000));
            ResponseEntity<String> issueResp = rest.exchange(
                    url, HttpMethod.POST,
                    new HttpEntity<>(req, headers()), String.class);
            assertThat(issueResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        }

        // Zero out balance so they all bounce
        drawer.setBalance(BigDecimal.ZERO);
        accRepo.save(drawer);

        // Present all 3 → all bounce
        for (int i = 0; i < 3; i++) {
            Long chequeId = chqRepo.findAll().get(i).getId();
            ResponseEntity<String> bounceResp = rest.exchange(
                    url + "/" + chequeId + "/present",
                    HttpMethod.POST,
                    new HttpEntity<>(headers()),
                    String.class);
            assertThat(bounceResp.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        }

        // Now the account must be BLOCKED
        Account updated = accRepo.findById(drawer.getId()).orElseThrow();
        assertThat(updated.getStatus()).isEqualTo(AccountStatus.BLOCKED);
    }
}
