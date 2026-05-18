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

class PostServiceTest {

    private static WireMockServer wireMock;
    private static CloseableHttpClient httpClient;
    private static PostService postService;

    @BeforeAll
    static void setup() {
        wireMock = new WireMockServer(WireMockConfiguration.wireMockConfig().dynamicPort());
        wireMock.start();

        wireMock.stubFor(get(urlPathEqualTo("/posts"))
                .withQueryParam("userId", equalTo("1"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[{\"userId\":1,\"id\":1,\"title\":\"Test Post\",\"body\":\"Test body\"}]")));

        wireMock.stubFor(post(urlPathEqualTo("/posts"))
                .willReturn(aResponse()
                        .withStatus(201)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"id\":101,\"title\":\"New Post\",\"body\":\"New body\"}")));

        wireMock.stubFor(get(urlPathEqualTo("/posts"))
                .withQueryParam("userId", equalTo("999"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("[]")));

        httpClient = HttpClients.createDefault();
        postService = new PostService(httpClient, "http://localhost:" + wireMock.port());
    }

    @AfterAll
    static void teardown() throws Exception {
        httpClient.close();
        wireMock.stop();
    }

    @Test
    void getPosts_returnsPostsForUser() throws Exception {
        JsonNode result = postService.getPosts(1);
        assertNotNull(result);
        assertTrue(result.isArray());
        assertEquals(1, result.size());
        assertEquals("Test Post", result.get(0).get("title").asText());
    }

    @Test
    void getPosts_returnsEmptyForUnknownUser() throws Exception {
        JsonNode result = postService.getPosts(999);
        assertNotNull(result);
        assertTrue(result.isArray());
        assertEquals(0, result.size());
    }

    @Test
    void createPost_returnsCreatedPost() throws Exception {
        JsonNode result = postService.createPost("New Post", "New body");
        assertNotNull(result);
        assertEquals(101, result.get("id").asInt());
        assertEquals("New Post", result.get("title").asText());
    }
}
