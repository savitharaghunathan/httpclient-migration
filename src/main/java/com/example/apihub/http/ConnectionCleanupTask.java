package com.example.apihub.http;

import java.util.concurrent.TimeUnit;

import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;

public class ConnectionCleanupTask {

    private static final Logger log = LoggerFactory.getLogger(ConnectionCleanupTask.class);
    private final PoolingHttpClientConnectionManager connectionManager;

    public ConnectionCleanupTask(PoolingHttpClientConnectionManager connectionManager) {
        this.connectionManager = connectionManager;
    }

    @Scheduled(fixedDelay = 30000)
    public void cleanupConnections() {
        log.debug("Running connection pool cleanup");
        connectionManager.closeExpiredConnections();
        connectionManager.closeIdleConnections(60, TimeUnit.SECONDS);
        log.debug("Pool stats: {}", connectionManager.getTotalStats());
    }
}
