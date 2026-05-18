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

class AuthServiceTest {

    private static WireMockServer wireMock;
    private static CloseableHttpClient httpClient;
    private static AuthService authService;

    @BeforeAll
    static void setup() {
        wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMock.start();

        wireMock.stubFor(post(urlEqualTo("/api/login"))
                .withBasicAuth("user", "pass")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Set-Cookie", "SESSION=abc123; Path=/")
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"authenticated\",\"user\":\"user\"}")));

        wireMock.stubFor(get(urlEqualTo("/api/secure"))
                .withBasicAuth("user", "pass")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"data\":\"secret-payload\",\"message\":\"Access granted\"}")));

        httpClient = HttpClients.createDefault();
        authService = new AuthService(httpClient, "http://localhost:" + wireMock.port());
    }

    @AfterAll
    static void teardown() throws Exception {
        httpClient.close();
        wireMock.stop();
    }

    @Test
    void login_returnsAuthenticatedStatus() throws Exception {
        JsonNode result = authService.login();
        assertNotNull(result);
        assertEquals("authenticated", result.get("status").asText());
    }

    @Test
    void getSecureData_returnsProtectedPayload() throws Exception {
        JsonNode result = authService.getSecureData();
        assertNotNull(result);
        assertEquals("secret-payload", result.get("data").asText());
    }
}
