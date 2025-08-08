package com.example.cheque_processing_service.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "cheques")
public class Cheque {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String number;
    private BigDecimal amount;
    private LocalDate issueDate;

    @Enumerated(EnumType.STRING)
    private ChequeStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "drawer_id")
    private Account drawer;

    public Cheque() {}

    public Cheque(String number, BigDecimal amount, Account drawer, LocalDate issueDate, ChequeStatus status) {
        this.number = number;
        this.amount = amount;
        this.drawer = drawer;
        this.issueDate = issueDate;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public ChequeStatus getStatus() {
        return status;
    }

    public void setStatus(ChequeStatus status) {
        this.status = status;
    }

    public Account getDrawer() {
        return drawer;
    }

    public void setDrawer(Account drawer) {
        this.drawer = drawer;
    }

    // Builder for tests and convenience
    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private Long id;
        private String number;
        private BigDecimal amount;
        private Account drawer;
        private LocalDate issueDate;
        private ChequeStatus status;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder number(String number) {
            this.number = number;
            return this;
        }

        public Builder amount(BigDecimal amount) {
            this.amount = amount;
            return this;
        }

        public Builder drawer(Account drawer) {
            this.drawer = drawer;
            return this;
        }

        public Builder issueDate(LocalDate issueDate) {
            this.issueDate = issueDate;
            return this;
        }

        public Builder status(ChequeStatus status) {
            this.status = status;
            return this;
        }

        public Cheque build() {
            Cheque c = new Cheque(number, amount, drawer, issueDate, status);
            c.setId(id);
            return c;
        }
    }
}
