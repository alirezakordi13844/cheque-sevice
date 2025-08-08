package com.example.cheque_processing_service.sayadmock;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/sayad")
public class SayadMockController {

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> registerCheque(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        response.put("trackingCode", "MOCK-SAYAD-TRACKING-CODE-12345");
        response.put("status", "REGISTERED");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify")
    public ResponseEntity<Map<String, Object>> verifyCheque(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "VERIFIED");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/cancel")
    public ResponseEntity<Map<String, Object>> cancelCheque(@RequestBody Map<String, Object> payload) {
        Map<String, Object> response = new HashMap<>();
        response.put("status", "CANCELLED");
        return ResponseEntity.ok(response);
    }
}
