package com.example.apihub.http;

import java.util.concurrent.TimeUnit;

import org.apache.http.config.Registry;
import org.apache.http.config.RegistryBuilder;
import org.apache.http.config.SocketConfig;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.conn.socket.ConnectionSocketFactory;
import org.apache.http.conn.socket.PlainConnectionSocketFactory;
import org.apache.http.conn.ssl.SSLConnectionSocketFactory;
import org.apache.http.HttpRequestInterceptor;
import org.apache.http.HttpResponseInterceptor;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.apache.http.ssl.SSLContexts;

public class HttpClientFactory {

    private final int maxTotal;
    private final int maxPerRoute;
    private final int connectTimeoutMs;
    private final int socketTimeoutMs;
    private final int connectionTtlMinutes;
    private final int maxRetries;

    private PoolingHttpClientConnectionManager connectionManager;

    public HttpClientFactory(int maxTotal, int maxPerRoute, int connectTimeoutMs,
                             int socketTimeoutMs, int connectionTtlMinutes, int maxRetries) {
        this.maxTotal = maxTotal;
        this.maxPerRoute = maxPerRoute;
        this.connectTimeoutMs = connectTimeoutMs;
        this.socketTimeoutMs = socketTimeoutMs;
        this.connectionTtlMinutes = connectionTtlMinutes;
        this.maxRetries = maxRetries;
    }

    public CloseableHttpClient createClient() {
        SSLConnectionSocketFactory sslFactory = new SSLConnectionSocketFactory(
                SSLContexts.createSystemDefault(),
                new String[]{"TLSv1.2", "TLSv1.3"},
                null,
                SSLConnectionSocketFactory.getDefaultHostnameVerifier());

        Registry<ConnectionSocketFactory> socketFactoryRegistry =
                RegistryBuilder.<ConnectionSocketFactory>create()
                        .register("https", sslFactory)
                        .register("http", PlainConnectionSocketFactory.getSocketFactory())
                        .build();

        connectionManager = new PoolingHttpClientConnectionManager(socketFactoryRegistry);
        connectionManager.setMaxTotal(maxTotal);
        connectionManager.setDefaultMaxPerRoute(maxPerRoute);

        SocketConfig socketConfig = SocketConfig.custom()
                .setSoTimeout(socketTimeoutMs)
                .build();

        RequestConfig requestConfig = RequestConfig.custom()
                .setConnectTimeout(connectTimeoutMs)
                .setSocketTimeout(socketTimeoutMs)
                .setCookieSpec(CookieSpecs.STANDARD)
                .build();

        return HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultSocketConfig(socketConfig)
                .setDefaultRequestConfig(requestConfig)
                .setConnectionTimeToLive(connectionTtlMinutes, TimeUnit.MINUTES)
                .setRetryHandler(new CustomRetryHandler(maxRetries))
                .addInterceptorLast((HttpRequestInterceptor) new LoggingInterceptor())
                .addInterceptorLast((HttpResponseInterceptor) new LoggingInterceptor())
                .build();
    }

    public PoolingHttpClientConnectionManager getConnectionManager() {
        return connectionManager;
    }
}
