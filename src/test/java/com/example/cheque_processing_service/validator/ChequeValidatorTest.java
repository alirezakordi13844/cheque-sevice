package com.example.cheque_processing_service.validator;

import com.example.cheque_processing_service.model.entity.Account;
import com.example.cheque_processing_service.model.entity.Cheque;
import com.example.cheque_processing_service.model.entity.ChequeStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class ChequeValidatorTest {

    private ChequeValidator validator;
    private Account account;

    @BeforeEach
    void init() {
        validator = new ChequeValidator();
        account = Account.builder().balance(BigDecimal.valueOf(1000)).build();
    }

    @Test void funds_ok() {
        assertDoesNotThrow(() ->
                validator.validateSufficientFunds(account, BigDecimal.valueOf(500)));
    }

    @Test void funds_fail() {
        assertThrows(IllegalArgumentException.class, () ->
                validator.validateSufficientFunds(account, BigDecimal.valueOf(2000)));
    }

    @Test void window_ok() {
        Cheque c = Cheque.builder()
                .issueDate(LocalDate.now().minusMonths(5))
                .status(ChequeStatus.ISSUED)
                .build();
        assertDoesNotThrow(() -> validator.validatePresentationWindow(c));
    }

    @Test void window_expired() {
        Cheque c = Cheque.builder()
                .issueDate(LocalDate.now().minusMonths(7))
                .status(ChequeStatus.ISSUED)
                .build();
        assertThrows(IllegalArgumentException.class, () ->
                validator.validatePresentationWindow(c));
    }
}
