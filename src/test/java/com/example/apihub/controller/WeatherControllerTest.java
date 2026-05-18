package com.example.apihub.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.apihub.service.WeatherService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.http.client.ClientProtocolException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(WeatherController.class)
class WeatherControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private WeatherService weatherService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void getWeather_returnsWeatherJson() throws Exception {
        ObjectNode weatherData = objectMapper.createObjectNode();
        weatherData.putArray("current_condition")
                .addObject()
                .put("temp_C", "22")
                .put("humidity", "45")
                .putArray("weatherDesc")
                .addObject()
                .put("value", "Clear skies");

        when(weatherService.getWeather("New York")).thenReturn(weatherData);

        mockMvc.perform(get("/api/weather").param("city", "New York"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.current_condition[0].temp_C").value("22"))
                .andExpect(jsonPath("$.current_condition[0].weatherDesc[0].value").value("Clear skies"));
    }

    @Test
    void getWeather_usesDefaultCity() throws Exception {
        ObjectNode weatherData = objectMapper.createObjectNode();
        weatherData.put("city", "London");

        when(weatherService.getWeather("London")).thenReturn(weatherData);

        mockMvc.perform(get("/api/weather"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("London"));
    }

    @Test
    void getWeather_propagatesServiceError() throws Exception {
        when(weatherService.getWeather("BadCity"))
                .thenThrow(new ClientProtocolException("Weather API error: Not Found"));

        assertThrows(Exception.class, () ->
                mockMvc.perform(get("/api/weather").param("city", "BadCity")),
                "Should propagate service errors");
    }
}
