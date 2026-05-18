package com.example.apihub.http;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;
import java.io.InterruptedIOException;
import java.net.UnknownHostException;

import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpRequest;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.conn.ConnectTimeoutException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class CustomRetryHandlerTest {

    private CustomRetryHandler handler;

    @BeforeEach
    void setup() {
        handler = new CustomRetryHandler(3);
    }

    private HttpClientContext contextWithRequest(HttpRequest request) {
        HttpClientContext ctx = HttpClientContext.create();
        ctx.setAttribute("http.request", request);
        return ctx;
    }

    @Test
    void retryRequest_exceedsMaxRetries_returnsFalse() {
        HttpRequest request = mock(HttpRequest.class);
        HttpClientContext ctx = contextWithRequest(request);

        boolean result = handler.retryRequest(new IOException("fail"), 4, ctx);
        assertFalse(result, "Should not retry after exceeding max retries");
    }

    @Test
    void retryRequest_interruptedException_returnsFalse() {
        HttpRequest request = mock(HttpRequest.class);
        HttpClientContext ctx = contextWithRequest(request);

        boolean result = handler.retryRequest(new InterruptedIOException("interrupted"), 1, ctx);
        assertFalse(result, "Should not retry on interrupted exception");
    }

    @Test
    void retryRequest_connectTimeout_returnsTrue() {
        HttpRequest request = mock(HttpRequest.class);
        HttpClientContext ctx = contextWithRequest(request);

        boolean result = handler.retryRequest(new ConnectTimeoutException("timeout"), 1, ctx);
        assertTrue(result, "Should retry on connect timeout");
    }

    @Test
    void retryRequest_idempotentRequest_returnsTrue() {
        HttpRequest request = mock(HttpRequest.class);
        HttpClientContext ctx = contextWithRequest(request);

        boolean result = handler.retryRequest(new UnknownHostException("host not found"), 1, ctx);
        assertTrue(result, "Should retry idempotent (non-entity-enclosing) requests");
    }

    @Test
    void retryRequest_nonIdempotentRequest_returnsFalse() {
        HttpEntityEnclosingRequest request = mock(HttpEntityEnclosingRequest.class);
        HttpClientContext ctx = contextWithRequest(request);

        boolean result = handler.retryRequest(new UnknownHostException("host not found"), 1, ctx);
        assertFalse(result, "Should not retry non-idempotent (entity-enclosing) requests");
    }

    @Test
    void retryRequest_withinMaxRetries_respectsLimit() {
        HttpRequest request = mock(HttpRequest.class);
        HttpClientContext ctx = contextWithRequest(request);

        assertTrue(handler.retryRequest(new ConnectTimeoutException("timeout"), 1, ctx));
        assertTrue(handler.retryRequest(new ConnectTimeoutException("timeout"), 2, ctx));
        assertTrue(handler.retryRequest(new ConnectTimeoutException("timeout"), 3, ctx));
        assertFalse(handler.retryRequest(new ConnectTimeoutException("timeout"), 4, ctx));
    }
}
