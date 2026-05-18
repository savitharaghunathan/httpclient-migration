package com.example.apihub.service;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

import java.util.LinkedHashMap;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class EchoServiceTest {

    private static WireMockServer wireMock;
    private static CloseableHttpClient httpClient;
    private static EchoService echoService;

    @BeforeAll
    static void setup() {
        wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMock.start();

        wireMock.stubFor(post(urlPathEqualTo("/post"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"data\":\"{\\\"key\\\":\\\"value\\\"}\",\"headers\":{\"Content-Type\":\"application/json\"}}")));

        httpClient = HttpClients.createDefault();
        echoService = new EchoService(httpClient, "http://localhost:" + wireMock.port());
    }

    @AfterAll
    static void teardown() throws Exception {
        httpClient.close();
        wireMock.stop();
    }

    @Test
    void echo_sendsAndReceivesPayload() throws Exception {
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("key", "value");
        JsonNode result = echoService.echo(payload);
        assertNotNull(result);
        assertTrue(result.has("data"));
    }
}
