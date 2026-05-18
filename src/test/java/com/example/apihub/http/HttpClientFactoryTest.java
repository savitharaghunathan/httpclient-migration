package com.example.apihub.http;

import static org.junit.jupiter.api.Assertions.*;

import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.conn.PoolingHttpClientConnectionManager;
import org.junit.jupiter.api.Test;

class HttpClientFactoryTest {

    @Test
    void createClient_returnsConfiguredClient() throws Exception {
        HttpClientFactory factory = new HttpClientFactory(50, 10, 30000, 30000, 2, 3);

        CloseableHttpClient client = factory.createClient();
        assertNotNull(client, "Factory should return a non-null CloseableHttpClient");

        client.close();
    }

    @Test
    void createClient_configuresConnectionManager() {
        HttpClientFactory factory = new HttpClientFactory(75, 15, 30000, 30000, 1, 2);

        factory.createClient();
        PoolingHttpClientConnectionManager manager = factory.getConnectionManager();

        assertNotNull(manager, "Connection manager should be accessible after client creation");
        assertEquals(75, manager.getMaxTotal(),
                "Max total connections should match configured value");
        assertEquals(15, manager.getDefaultMaxPerRoute(),
                "Max per route should match configured value");
    }

    @Test
    void getConnectionManager_returnsNullBeforeClientCreation() {
        HttpClientFactory factory = new HttpClientFactory(50, 10, 30000, 30000, 1, 3);

        assertNull(factory.getConnectionManager(),
                "Connection manager should be null before createClient is called");
    }

    @Test
    void createClient_supportsMultipleClients() throws Exception {
        HttpClientFactory factory1 = new HttpClientFactory(25, 5, 10000, 10000, 1, 1);
        HttpClientFactory factory2 = new HttpClientFactory(100, 20, 60000, 60000, 5, 3);

        CloseableHttpClient client1 = factory1.createClient();
        CloseableHttpClient client2 = factory2.createClient();

        assertNotNull(client1);
        assertNotNull(client2);
        assertNotEquals(client1, client2, "Each factory call should produce a distinct client");

        assertEquals(25, factory1.getConnectionManager().getMaxTotal());
        assertEquals(100, factory2.getConnectionManager().getMaxTotal());

        client1.close();
        client2.close();
    }

    @Test
    void createClient_poolStatsInitiallyEmpty() {
        HttpClientFactory factory = new HttpClientFactory(50, 10, 30000, 30000, 1, 3);
        factory.createClient();

        PoolingHttpClientConnectionManager manager = factory.getConnectionManager();
        assertEquals(0, manager.getTotalStats().getLeased(),
                "No connections should be leased initially");
        assertEquals(0, manager.getTotalStats().getAvailable(),
                "No connections should be available initially");
    }
}
