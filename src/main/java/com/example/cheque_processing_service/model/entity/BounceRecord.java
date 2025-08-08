package com.example.cheque_processing_service.model.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
public class BounceRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Cheque cheque;

    private LocalDate bounceDate;

    private String reason;

    public BounceRecord() {
    }

    public BounceRecord(Cheque cheque, LocalDate bounceDate, String reason) {
        this.cheque = cheque;
        this.bounceDate = bounceDate;
        this.reason = reason;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Cheque getCheque() {
        return cheque;
    }

    public void setCheque(Cheque cheque) {
        this.cheque = cheque;
    }

    public LocalDate getBounceDate() {
        return bounceDate;
    }

    public void setBounceDate(LocalDate bounceDate) {
        this.bounceDate = bounceDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
