package com.example.apihub.controller;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.apihub.service.AuthService;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public ResponseEntity<JsonNode> login() throws IOException {
        JsonNode result = authService.login();
        return ResponseEntity.ok(result);
    }

    @GetMapping("/session")
    public ResponseEntity<JsonNode> getSecureData() throws IOException {
        JsonNode result = authService.getSecureData();
        return ResponseEntity.ok(result);
    }
}
