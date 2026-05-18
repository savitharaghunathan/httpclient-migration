package com.example.apihub.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.apihub.model.AggregateResponse;
import com.example.apihub.service.AggregatorService;

@RestController
@RequestMapping("/api/aggregate")
public class AggregateController {

    private final AggregatorService aggregatorService;

    public AggregateController(AggregatorService aggregatorService) {
        this.aggregatorService = aggregatorService;
    }

    @GetMapping
    public ResponseEntity<AggregateResponse> aggregate(
            @RequestParam(defaultValue = "London") String city,
            @RequestParam(defaultValue = "1") int userId) {
        AggregateResponse result = aggregatorService.aggregate(city, userId);
        return ResponseEntity.ok(result);
    }
}
