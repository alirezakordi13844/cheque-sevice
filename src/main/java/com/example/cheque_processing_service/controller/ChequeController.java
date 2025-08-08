// src/main/java/com/example/cheque_processing_service/controller/ChequeController.java
package com.example.cheque_processing_service.controller;

import com.example.cheque_processing_service.dto.ChequeRequest;
import com.example.cheque_processing_service.dto.ChequeResponse;
import com.example.cheque_processing_service.dto.PresentResponse;
import com.example.cheque_processing_service.service.ChequeService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cheques")
public class ChequeController {

    private final ChequeService chequeService;

    public ChequeController(ChequeService chequeService) {
        this.chequeService = chequeService;
    }

    @PostMapping
    public ResponseEntity<ChequeResponse> createCheque(@RequestBody ChequeRequest request) {
        ChequeResponse response = chequeService.createCheque(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * ارائهٔ چک فقط به شناسهٔ چک نیاز دارد؛ body لازم نیست.
     */
    @PostMapping("/{id}/present")
    public ResponseEntity<PresentResponse> presentCheque(@PathVariable Long id) {
        PresentResponse response = chequeService.presentCheque(id);
        return ResponseEntity.ok(response);
    }
}
