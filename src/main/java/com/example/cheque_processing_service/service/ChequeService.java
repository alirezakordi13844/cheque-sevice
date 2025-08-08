// src/main/java/com/example/cheque_processing_service/service/ChequeService.java
package com.example.cheque_processing_service.service;

import com.example.cheque_processing_service.client.SayadClient;
import com.example.cheque_processing_service.dto.ChequeRequest;
import com.example.cheque_processing_service.dto.ChequeResponse;
import com.example.cheque_processing_service.dto.PresentResponse;
import com.example.cheque_processing_service.exception.ChequeBouncedException;
import com.example.cheque_processing_service.model.entity.*;
import com.example.cheque_processing_service.repository.AccountRepository;
import com.example.cheque_processing_service.repository.BounceRecordRepository;
import com.example.cheque_processing_service.repository.ChequeRepository;
import com.example.cheque_processing_service.validator.ChequeValidator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Service
public class ChequeService {

    private final ChequeRepository chequeRepository;
    private final AccountRepository accountRepository;
    private final BounceRecordRepository bounceRecordRepository;
    private final ChequeValidator chequeValidator;
    private final SayadClient sayadClient;

    public ChequeService(ChequeRepository chequeRepository,
                         AccountRepository accountRepository,
                         BounceRecordRepository bounceRecordRepository,
                         ChequeValidator chequeValidator,
                         SayadClient sayadClient) {
        this.chequeRepository = chequeRepository;
        this.accountRepository = accountRepository;
        this.bounceRecordRepository = bounceRecordRepository;
        this.chequeValidator = chequeValidator;
        this.sayadClient = sayadClient;
    }

    @Transactional
    public ChequeResponse createCheque(ChequeRequest req) {
        Account drawer = accountRepository.findById(req.getDrawerId())
                .orElseThrow(() -> new RuntimeException("Account not found: " + req.getDrawerId()));

        chequeValidator.validateSufficientFunds(drawer, req.getAmount());
        sayadClient.registerCheque(req.getNumber(), req.getAmount());

        Cheque saved = chequeRepository.save(new Cheque(
                req.getNumber(), req.getAmount(), drawer,
                LocalDate.now(), ChequeStatus.ISSUED));

        return new ChequeResponse(
                saved.getId(), saved.getNumber(), saved.getAmount(),
                saved.getIssueDate(), saved.getStatus().name());
    }

    @Transactional(noRollbackFor = ChequeBouncedException.class)
    public PresentResponse presentCheque(Long chequeId) {
        Cheque cheque = chequeRepository.findById(chequeId)
                .orElseThrow(() -> new RuntimeException("Cheque not found: " + chequeId));

        if (ChronoUnit.MONTHS.between(cheque.getIssueDate(), LocalDate.now()) > 6) {
            cheque.setStatus(ChequeStatus.EXPIRED);
            chequeRepository.save(cheque);
            return new PresentResponse("EXPIRED", "Cheque has expired.");
        }

        sayadClient.presentCheque(chequeId);

        Account drawer = cheque.getDrawer();
        BigDecimal amount  = cheque.getAmount();

        if (drawer.getBalance().compareTo(amount) < 0) {
            cheque.setStatus(ChequeStatus.BOUNCED);
            chequeRepository.save(cheque);

            bounceRecordRepository.save(
                    new BounceRecord(cheque, LocalDate.now(), "Insufficient funds"));

            long recent = bounceRecordRepository
                    .countBouncesInLastYear(drawer, LocalDate.now().minusYears(1));

            if (recent >= 3) {
                drawer.setStatus(AccountStatus.BLOCKED);
                accountRepository.save(drawer);
            }
            throw new ChequeBouncedException("Cheque bounced – insufficient funds");
        }

        drawer.setBalance(drawer.getBalance().subtract(amount));
        accountRepository.save(drawer);

        cheque.setStatus(ChequeStatus.PAID);
        chequeRepository.save(cheque);

        return new PresentResponse("PAID", "Cheque paid successfully.");
    }
}
