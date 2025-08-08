// src/main/java/com/example/cheque_processing_service/service/ChequeService.java
package com.example.cheque_processing_service.service;

import com.example.cheque_processing_service.client.SayadClient;
import com.example.cheque_processing_service.dto.ChequeRequest;
import com.example.cheque_processing_service.dto.ChequeResponse;
import com.example.cheque_processing_service.dto.PresentResponse;
import com.example.cheque_processing_service.exception.ChequeBouncedException;
import com.example.cheque_processing_service.model.entity.Account;
import com.example.cheque_processing_service.model.entity.AccountStatus;
import com.example.cheque_processing_service.model.entity.BounceRecord;
import com.example.cheque_processing_service.model.entity.Cheque;
import com.example.cheque_processing_service.model.entity.ChequeStatus;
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
    public ChequeResponse createCheque(ChequeRequest request) {
        // ۱. بارگذاری حساب صادرکننده
        Account drawer = accountRepository.findById(request.getDrawerId())
                .orElseThrow(() -> new RuntimeException("Account not found: " + request.getDrawerId()));

        // ۲. اعتبارسنجی پیش از صدور
        chequeValidator.validateSufficientFunds(drawer, request.getAmount());

        // ۳. ثبت در سامانه صیاد
        sayadClient.registerCheque(request.getNumber(), request.getAmount());

        // ۴. ساخت و ذخیره چک
        Cheque cheque = new Cheque(
                request.getNumber(),
                request.getAmount(),
                drawer,
                LocalDate.now(),
                ChequeStatus.ISSUED
        );
        Cheque saved = chequeRepository.save(cheque);

        // ۵. پاسخ به کلاینت
        return new ChequeResponse(
                saved.getId(),
                saved.getNumber(),
                saved.getAmount(),
                saved.getIssueDate(),
                saved.getStatus().name()
        );
    }

    @Transactional(noRollbackFor = ChequeBouncedException.class)
    public PresentResponse presentCheque(Long chequeId, PresentRequest request) {
        // ۱. بارگذاری چک
        Cheque cheque = chequeRepository.findById(chequeId)
                .orElseThrow(() -> new RuntimeException("Cheque not found: " + chequeId));

        // ۲. تطابق شماره
        if (!cheque.getNumber().equals(request.getNumber())) {
            throw new RuntimeException("Cheque number mismatch");
        }

        // ۳. بررسی انقضا (۶ ماه پس از صدور)
        LocalDate issued = cheque.getIssueDate();
        if (ChronoUnit.MONTHS.between(issued, LocalDate.now()) > 6) {
            cheque.setStatus(ChequeStatus.EXPIRED);
            chequeRepository.save(cheque);
            return new PresentResponse("EXPIRED", "Cheque has expired.");
        }

        // ۴. پرداخت یا برگشت
        Account drawer = cheque.getDrawer();
        BigDecimal balance = drawer.getBalance();
        BigDecimal amount  = cheque.getAmount();

        if (balance.compareTo(amount) < 0) {
            // برگشت چک
            cheque.setStatus(ChequeStatus.BOUNCED);
            chequeRepository.save(cheque);

            BounceRecord bounce = new BounceRecord(cheque, LocalDate.now(), "Insufficient funds");
            bounceRecordRepository.save(bounce);

            long recentBounces = bounceRecordRepository
                    .countBouncesInLastYear(drawer, LocalDate.now().minusYears(1));
            if (recentBounces >= 3) {
                drawer.setStatus(AccountStatus.BLOCKED);
                accountRepository.save(drawer);
            }

            throw new ChequeBouncedException("Cheque bounced – insufficient funds");
        }

        // پرداخت موفق
        drawer.setBalance(balance.subtract(amount));
        accountRepository.save(drawer);

        cheque.setStatus(ChequeStatus.CLEARED);
        chequeRepository.save(cheque);

        return new PresentResponse("CLEARED", "Cheque cleared successfully.");
    }
}
