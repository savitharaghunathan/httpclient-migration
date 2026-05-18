package com.example.apihub.controller;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.apihub.service.WeatherService;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/weather")
public class WeatherController {

    private final WeatherService weatherService;

    public WeatherController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public ResponseEntity<JsonNode> getWeather(
            @RequestParam(defaultValue = "London") String city) throws IOException {
        JsonNode weather = weatherService.getWeather(city);
        return ResponseEntity.ok(weather);
    }
}
