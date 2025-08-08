// src/main/java/com/example/cheque_processing_service/dto/ChequeRequest.java
package com.example.cheque_processing_service.dto;

import java.math.BigDecimal;

public class ChequeRequest {
    private Long drawerId;
    private String number;
    private BigDecimal amount;

    public ChequeRequest() {}

    public ChequeRequest(Long drawerId, String number, BigDecimal amount) {
        this.drawerId = drawerId;
        this.number = number;
        this.amount = amount;
    }

    public Long getDrawerId() { return drawerId; }
    public void setDrawerId(Long drawerId) { this.drawerId = drawerId; }

    public String getNumber() { return number; }
    public void setNumber(String number) { this.number = number; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
}
