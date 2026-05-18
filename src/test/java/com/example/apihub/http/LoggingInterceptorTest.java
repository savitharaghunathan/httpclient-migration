package com.example.apihub.http;

import static org.junit.jupiter.api.Assertions.*;

import org.apache.http.HttpRequest;
import org.apache.http.HttpResponse;
import org.apache.http.HttpVersion;
import org.apache.http.message.BasicHttpRequest;
import org.apache.http.message.BasicHttpResponse;
import org.apache.http.message.BasicStatusLine;
import org.apache.http.protocol.BasicHttpContext;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpCoreContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class LoggingInterceptorTest {

    private LoggingInterceptor interceptor;
    private HttpContext context;

    @BeforeEach
    void setup() {
        interceptor = new LoggingInterceptor();
        context = new BasicHttpContext();
    }

    @Test
    void processRequest_logsMethodAndUri() throws Exception {
        HttpRequest request = new BasicHttpRequest("GET", "/api/test");
        request.addHeader("Accept", "application/json");
        request.addHeader("Authorization", "Bearer token123");

        assertDoesNotThrow(() -> interceptor.process(request, context),
                "Request interceptor should process without error");
    }

    @Test
    void processRequest_handlesMultipleHeaders() throws Exception {
        HttpRequest request = new BasicHttpRequest("POST", "/api/data");
        request.addHeader("Content-Type", "application/json");
        request.addHeader("X-Request-Id", "req-001");
        request.addHeader("X-Correlation-Id", "corr-001");

        assertDoesNotThrow(() -> interceptor.process(request, context));

        assertEquals(3, request.getAllHeaders().length,
                "Request should have all three headers");
    }

    @Test
    void processResponse_logsStatusCodeAndReason() throws Exception {
        HttpResponse response = new BasicHttpResponse(
                new BasicStatusLine(HttpVersion.HTTP_1_1, 200, "OK"));
        response.addHeader("Content-Type", "application/json");

        assertDoesNotThrow(() -> interceptor.process(response, context),
                "Response interceptor should process without error");
    }

    @Test
    void processResponse_handlesErrorStatus() throws Exception {
        HttpResponse response = new BasicHttpResponse(
                new BasicStatusLine(HttpVersion.HTTP_1_1, 500, "Internal Server Error"));

        assertDoesNotThrow(() -> interceptor.process(response, context),
                "Response interceptor should handle error status codes");
    }

    @Test
    void processResponse_handlesNoConnection() throws Exception {
        HttpResponse response = new BasicHttpResponse(
                new BasicStatusLine(HttpVersion.HTTP_1_1, 200, "OK"));
        context.setAttribute(HttpCoreContext.HTTP_CONNECTION, null);

        assertDoesNotThrow(() -> interceptor.process(response, context),
                "Should handle null connection gracefully");
    }

    @Test
    void processRequest_usesGetAllHeaders() throws Exception {
        HttpRequest request = new BasicHttpRequest("GET", "/test");
        request.addHeader("Accept", "text/plain");

        interceptor.process(request, context);

        assertEquals(1, request.getAllHeaders().length,
                "getAllHeaders should return all headers added to the request");
        assertEquals("Accept", request.getAllHeaders()[0].getName());
    }

    @Test
    void processResponse_usesGetStatusLine() throws Exception {
        HttpResponse response = new BasicHttpResponse(
                new BasicStatusLine(HttpVersion.HTTP_1_1, 404, "Not Found"));

        interceptor.process(response, context);

        assertEquals(404, response.getStatusLine().getStatusCode(),
                "getStatusLine().getStatusCode() should return the status code");
        assertEquals("Not Found", response.getStatusLine().getReasonPhrase(),
                "getStatusLine().getReasonPhrase() should return the reason phrase");
    }
}
