package com.example.cheque_processing_service.validator;

import com.example.cheque_processing_service.model.entity.Account;
import com.example.cheque_processing_service.model.entity.Cheque;
import java.math.BigDecimal;
import java.time.LocalDate;

import com.example.cheque_processing_service.model.entity.ChequeStatus;
import org.springframework.stereotype.Component;

@Component
public class ChequeValidator {

    /**
     * Throws IllegalArgumentException if balance < amount
     */
    public void validateSufficientFunds(Account account, BigDecimal amount) {
        if (account.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException("Insufficient funds");
        }
    }

    /**
     * Throws IllegalArgumentException if cheque is older than 6 months.
     */
    public void validatePresentationWindow(Cheque cheque) {
        LocalDate expiry = cheque.getIssueDate().plusMonths(6);
        if (LocalDate.now().isAfter(expiry)) {
            cheque.setStatus(ChequeStatus.EXPIRED);
            throw new IllegalArgumentException("Cheque expired");
        }
    }
}
