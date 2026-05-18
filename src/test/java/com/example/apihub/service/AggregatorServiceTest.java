package com.example.apihub.service;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

import com.example.apihub.model.AggregateResponse;
import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class AggregatorServiceTest {

    private static WireMockServer wireMock;
    private static CloseableHttpClient httpClient;
    private static AggregatorService aggregatorService;

    @BeforeAll
    static void setup() {
        wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMock.start();
        String baseUrl = "http://localhost:" + wireMock.port();

        wireMock.stubFor(get(urlPathEqualTo("/London"))
                .withQueryParam("format", equalTo("j1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"current_condition\":[{\"temp_C\":\"18\",\"weatherDesc\":[{\"value\":\"Sunny\"}]}]}")));

        wireMock.stubFor(get(urlPathEqualTo("/posts"))
                .withQueryParam("userId", equalTo("1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"userId\":1,\"id\":1,\"title\":\"First Post\",\"body\":\"Hello World\"}]")));

        wireMock.stubFor(post(urlPathEqualTo("/post"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"data\":\"{\\\"source\\\":\\\"aggregator\\\"}\",\"origin\":\"127.0.0.1\"}")));

        httpClient = HttpClients.createDefault();

        WeatherService weatherService = new WeatherService(httpClient, baseUrl);
        PostService postService = new PostService(httpClient, baseUrl);
        EchoService echoService = new EchoService(httpClient, baseUrl);

        aggregatorService = new AggregatorService(weatherService, postService, echoService);
    }

    @AfterAll
    static void teardown() throws Exception {
        httpClient.close();
        wireMock.stop();
    }

    @Test
    void aggregate_returnsAllThreeResults() {
        AggregateResponse result = aggregatorService.aggregate("London", 1);

        assertNotNull(result, "Aggregate response should not be null");
        assertNotNull(result.getWeather(), "Weather data should be present");
        assertNotNull(result.getPosts(), "Posts data should be present");
        assertNotNull(result.getEcho(), "Echo data should be present");
    }

    @Test
    void aggregate_weatherContainsExpectedData() {
        AggregateResponse result = aggregatorService.aggregate("London", 1);

        assertTrue(result.getWeather().has("current_condition"),
                "Weather should contain current_condition");
        assertEquals("18",
                result.getWeather().get("current_condition").get(0).get("temp_C").asText(),
                "Temperature should match the stub response");
    }

    @Test
    void aggregate_postsContainsExpectedData() {
        AggregateResponse result = aggregatorService.aggregate("London", 1);

        assertTrue(result.getPosts().isArray(), "Posts should be an array");
        assertEquals("First Post",
                result.getPosts().get(0).get("title").asText(),
                "Post title should match the stub response");
    }

    @Test
    void aggregate_echoContainsExpectedData() {
        AggregateResponse result = aggregatorService.aggregate("London", 1);

        assertTrue(result.getEcho().has("data"), "Echo should contain data field");
    }

    @Test
    void aggregate_handlesPartialFailureGracefully() {
        wireMock.stubFor(get(urlPathEqualTo("/ErrorCity"))
                .withQueryParam("format", equalTo("j1"))
                .willReturn(aResponse().withStatus(500).withBody("Server Error")));

        AggregateResponse result = aggregatorService.aggregate("ErrorCity", 1);

        assertNull(result.getWeather(), "Weather should be null when the API fails");
        assertNotNull(result.getPosts(), "Posts should still succeed when weather fails");
        assertNotNull(result.getEcho(), "Echo should still succeed when weather fails");
    }
}
