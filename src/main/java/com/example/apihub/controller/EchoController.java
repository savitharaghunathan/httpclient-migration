package com.example.apihub.controller;

import java.io.IOException;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.apihub.service.EchoService;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/echo")
public class EchoController {

    private final EchoService echoService;

    public EchoController(EchoService echoService) {
        this.echoService = echoService;
    }

    @PostMapping
    public ResponseEntity<JsonNode> echo(@RequestBody Map<String, Object> payload)
            throws IOException {
        JsonNode result = echoService.echo(payload);
        return ResponseEntity.ok(result);
    }
}
