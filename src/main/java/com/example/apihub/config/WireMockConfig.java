package com.example.apihub.config;

import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.wireMockConfig;

@Configuration
public class WireMockConfig {

    private static final Logger log = LoggerFactory.getLogger(WireMockConfig.class);

    @Value("${apihub.wiremock.port}")
    private int port;

    private WireMockServer wireMockServer;

    @PostConstruct
    public void startWireMock() {
        wireMockServer = new WireMockServer(wireMockConfig().port(port));
        wireMockServer.start();
        WireMock.configureFor("localhost", port);
        log.info("WireMock started on port {}", port);

        setupStubs();
    }

    private void setupStubs() {
        wireMockServer.stubFor(post(urlEqualTo("/api/login"))
                .withBasicAuth("user", "pass")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Set-Cookie", "SESSION=abc123; Path=/")
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"authenticated\",\"user\":\"user\"}")));

        wireMockServer.stubFor(get(urlEqualTo("/api/secure"))
                .withBasicAuth("user", "pass")
                .withCookie("SESSION", matching(".*"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"data\":\"secret-payload\",\"message\":\"Access granted\"}")));

        wireMockServer.stubFor(get(urlEqualTo("/api/secure"))
                .atPriority(10)
                .willReturn(aResponse()
                        .withStatus(401)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"error\":\"Unauthorized\"}")));

        wireMockServer.stubFor(get(urlEqualTo("/api/retry"))
                .inScenario("retry-scenario")
                .whenScenarioStateIs("Started")
                .willReturn(aResponse().withStatus(503).withBody("Service Unavailable"))
                .willSetStateTo("first-fail"));

        wireMockServer.stubFor(get(urlEqualTo("/api/retry"))
                .inScenario("retry-scenario")
                .whenScenarioStateIs("first-fail")
                .willReturn(aResponse().withStatus(503).withBody("Service Unavailable"))
                .willSetStateTo("second-fail"));

        wireMockServer.stubFor(get(urlEqualTo("/api/retry"))
                .inScenario("retry-scenario")
                .whenScenarioStateIs("second-fail")
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{\"status\":\"ok\",\"attempt\":3}")));

        log.info("WireMock stubs configured");
    }

    @PreDestroy
    public void stopWireMock() {
        if (wireMockServer != null && wireMockServer.isRunning()) {
            wireMockServer.stop();
            log.info("WireMock stopped");
        }
    }
}
