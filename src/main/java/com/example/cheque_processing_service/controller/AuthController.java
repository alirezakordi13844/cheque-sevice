package com.example.cheque_processing_service.controller;

import com.example.cheque_processing_service.security.JwtUtil;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AuthController {

    private final JwtUtil jwtUtil;

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @GetMapping("/token")
    public ResponseEntity<String> generateToken() {
        String token = jwtUtil.generateToken("teller1", "ROLE_TELLER");
        return ResponseEntity.ok(token);
    }
}
