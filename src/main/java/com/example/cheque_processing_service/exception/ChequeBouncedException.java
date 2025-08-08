package com.example.cheque_processing_service.exception;

public class ChequeBouncedException extends RuntimeException {
    public ChequeBouncedException(String message) {
        super(message);
    }
}
