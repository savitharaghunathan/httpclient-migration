package com.example.apihub.http;

import java.io.IOException;
import javax.net.ssl.SSLSession;

import org.apache.http.Header;
import org.apache.http.HttpException;
import org.apache.http.HttpRequest;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.HttpResponse;
import org.apache.http.HttpResponseInterceptor;
import org.apache.http.conn.ManagedHttpClientConnection;
import org.apache.http.protocol.HttpContext;
import org.apache.http.protocol.HttpCoreContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LoggingInterceptor implements HttpRequestInterceptor, HttpResponseInterceptor {

    private static final Logger log = LoggerFactory.getLogger(LoggingInterceptor.class);

    @Override
    public void process(HttpRequest request, HttpContext context) throws HttpException, IOException {
        log.info(">> {} {}", request.getRequestLine().getMethod(), request.getRequestLine().getUri());
        Header[] headers = request.getAllHeaders();
        for (Header header : headers) {
            log.debug(">> {}: {}", header.getName(), header.getValue());
        }
    }

    @Override
    public void process(HttpResponse response, HttpContext context) throws HttpException, IOException {
        int statusCode = response.getStatusLine().getStatusCode();
        String reasonPhrase = response.getStatusLine().getReasonPhrase();
        log.info("<< {} {}", statusCode, reasonPhrase);

        Header[] headers = response.getAllHeaders();
        for (Header header : headers) {
            log.debug("<< {}: {}", header.getName(), header.getValue());
        }

        ManagedHttpClientConnection conn = (ManagedHttpClientConnection)
                context.getAttribute(HttpCoreContext.HTTP_CONNECTION);
        if (conn != null && conn.isOpen()) {
            SSLSession sslSession = conn.getSSLSession();
            if (sslSession != null) {
                log.debug("SSL Protocol: {}, Cipher: {}",
                        sslSession.getProtocol(), sslSession.getCipherSuite());
            }
        }
    }
}
