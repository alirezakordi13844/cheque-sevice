// src/main/java/com/example/cheque_processing_service/dto/PresentResponse.java
package com.example.cheque_processing_service.dto;

public class PresentResponse {
    private String message;
    private String status;

    public PresentResponse() {}

    public PresentResponse(String message, String status) {
        this.message = message;
        this.status = status;
    }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
