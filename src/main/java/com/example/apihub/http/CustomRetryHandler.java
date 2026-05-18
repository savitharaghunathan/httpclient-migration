package com.example.apihub.http;

import java.io.IOException;
import java.io.InterruptedIOException;

import org.apache.http.HttpEntityEnclosingRequest;
import org.apache.http.HttpRequest;
import org.apache.http.client.HttpRequestRetryHandler;
import org.apache.http.client.protocol.HttpClientContext;
import org.apache.http.conn.ConnectTimeoutException;
import org.apache.http.protocol.HttpContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CustomRetryHandler implements HttpRequestRetryHandler {

    private static final Logger log = LoggerFactory.getLogger(CustomRetryHandler.class);
    private final int maxRetries;

    public CustomRetryHandler(int maxRetries) {
        this.maxRetries = maxRetries;
    }

    @Override
    public boolean retryRequest(IOException exception, int executionCount, HttpContext context) {
        if (executionCount > maxRetries) {
            log.warn("Max retries ({}) exceeded", maxRetries);
            return false;
        }
        if (exception instanceof ConnectTimeoutException) {
            log.info("Connect timeout, retrying (attempt {})", executionCount);
            return true;
        }
        if (exception instanceof InterruptedIOException) {
            log.warn("Request interrupted, not retrying");
            return false;
        }
        HttpClientContext clientContext = HttpClientContext.adapt(context);
        HttpRequest request = clientContext.getRequest();
        boolean idempotent = !(request instanceof HttpEntityEnclosingRequest);
        if (idempotent) {
            log.info("Idempotent request failed, retrying (attempt {})", executionCount);
        }
        return idempotent;
    }
}
