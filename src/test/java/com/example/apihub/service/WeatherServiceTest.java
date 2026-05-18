package com.example.apihub.service;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class WeatherServiceTest {

    private static WireMockServer wireMock;
    private static CloseableHttpClient httpClient;
    private static WeatherService weatherService;

    @BeforeAll
    static void setup() {
        wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMock.start();

        wireMock.stubFor(get(urlPathEqualTo("/London"))
                .withQueryParam("format", equalTo("j1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"current_condition\":[{\"temp_C\":\"15\",\"weatherDesc\":[{\"value\":\"Partly cloudy\"}]}]}")));

        wireMock.stubFor(get(urlPathEqualTo("/UnknownCity"))
                .withQueryParam("format", equalTo("j1"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withBody("Not Found")));

        httpClient = HttpClients.createDefault();
        weatherService = new WeatherService(httpClient, "http://localhost:" + wireMock.port());
    }

    @AfterAll
    static void teardown() throws Exception {
        httpClient.close();
        wireMock.stop();
    }

    @Test
    void getWeather_returnsWeatherData() throws Exception {
        JsonNode result = weatherService.getWeather("London");
        assertNotNull(result);
        assertTrue(result.has("current_condition"));
        assertEquals("15", result.get("current_condition").get(0).get("temp_C").asText());
    }

    @Test
    void getWeather_throwsOnNotFound() {
        assertThrows(Exception.class, () -> weatherService.getWeather("UnknownCity"));
    }
}
