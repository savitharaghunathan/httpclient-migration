package com.example.apihub.service;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;

import org.apache.http.HttpEntity;
import org.apache.http.HttpHost;
import org.apache.http.auth.AuthScope;
import org.apache.http.auth.UsernamePasswordCredentials;
import org.apache.http.client.AuthCache;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.impl.auth.BasicScheme;
import org.apache.http.impl.client.BasicAuthCache;
import org.apache.http.impl.client.BasicCookieStore;
import org.apache.http.impl.client.BasicCredentialsProvider;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private final CloseableHttpClient httpClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();
    private final BasicCookieStore cookieStore = new BasicCookieStore();

    public AuthService(CloseableHttpClient httpClient,
                       @Value("${apihub.wiremock.base-url}") String baseUrl) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
    }

    private HttpClientContext createAuthContext() {
        BasicCredentialsProvider credentialsProvider = new BasicCredentialsProvider();
        credentialsProvider.setCredentials(
                AuthScope.ANY,
                new UsernamePasswordCredentials("user", "pass"));

        URI uri = URI.create(baseUrl);
        HttpHost targetHost = new HttpHost(uri.getHost(), uri.getPort(), uri.getScheme());
        AuthCache authCache = new BasicAuthCache();
        authCache.put(targetHost, new BasicScheme());

        HttpClientContext context = HttpClientContext.create();
        context.setCookieStore(cookieStore);
        context.setCredentialsProvider(credentialsProvider);
        context.setAuthCache(authCache);
        context.setRequestConfig(RequestConfig.custom()
                .setCookieSpec(CookieSpecs.STANDARD)
                .build());
        return context;
    }

    public JsonNode login() throws IOException {
        HttpPost request = new HttpPost(baseUrl + "/api/login");
        HttpClientContext context = createAuthContext();

        return httpClient.execute(request, response -> {
            int status = response.getStatusLine().getStatusCode();
            if (status >= 300) {
                throw new ClientProtocolException("Login failed: " + status);
            }
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                return null;
            }
            try (InputStream is = entity.getContent()) {
                return objectMapper.readTree(is);
            }
        }, context);
    }

    public JsonNode getSecureData() throws IOException {
        HttpGet request = new HttpGet(baseUrl + "/api/secure");
        HttpClientContext context = createAuthContext();

        return httpClient.execute(request, response -> {
            int status = response.getStatusLine().getStatusCode();
            if (status >= 300) {
                throw new ClientProtocolException("Secure request failed: " + status);
            }
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                return null;
            }
            try (InputStream is = entity.getContent()) {
                return objectMapper.readTree(is);
            }
        }, context);
    }
}
