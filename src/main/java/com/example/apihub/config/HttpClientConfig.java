package com.example.apihub.config;

import javax.annotation.PreDestroy;

import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import com.example.apihub.http.ConnectionCleanupTask;
import com.example.apihub.http.HttpClientFactory;

@Configuration
public class HttpClientConfig {

    private static final Logger log = LoggerFactory.getLogger(HttpClientConfig.class);

    @Value("${apihub.httpclient.max-total}")
    private int maxTotal;

    @Value("${apihub.httpclient.max-per-route}")
    private int maxPerRoute;

    @Value("${apihub.httpclient.connect-timeout-ms}")
    private int connectTimeoutMs;

    @Value("${apihub.httpclient.socket-timeout-ms}")
    private int socketTimeoutMs;

    @Value("${apihub.httpclient.connection-ttl-minutes}")
    private int connectionTtlMinutes;

    @Value("${apihub.httpclient.max-retries}")
    private int maxRetries;

    private CloseableHttpClient httpClient;

    @Bean
    public HttpClientFactory httpClientFactory() {
        return new HttpClientFactory(maxTotal, maxPerRoute, connectTimeoutMs,
                socketTimeoutMs, connectionTtlMinutes, maxRetries);
    }

    @Bean
    public CloseableHttpClient httpClient(HttpClientFactory factory) {
        httpClient = factory.createClient();
        return httpClient;
    }

    @Bean
    public PoolingHttpClientConnectionManager connectionManager(HttpClientFactory factory) {
        return factory.getConnectionManager();
    }

    @Bean
    public ConnectionCleanupTask connectionCleanupTask(PoolingHttpClientConnectionManager connectionManager) {
        return new ConnectionCleanupTask(connectionManager);
    }

    @PreDestroy
    public void close() throws Exception {
        if (httpClient != null) {
            log.info("Closing HttpClient");
            httpClient.close();
        }
    }
}
