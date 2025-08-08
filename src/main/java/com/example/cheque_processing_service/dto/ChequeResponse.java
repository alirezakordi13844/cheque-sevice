// src/main/java/com/example/cheque_processing_service/dto/ChequeResponse.java
package com.example.cheque_processing_service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ChequeResponse {
    private Long id;
    private String number;
    private BigDecimal amount;
    private LocalDate issueDate;
    private String status;

    public ChequeResponse() {}

    public ChequeResponse(Long id, String number, BigDecimal amount, LocalDate issueDate, String status) {
        this.id = id;
        this.number = number;
        this.amount = amount;
        this.issueDate = issueDate;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
