package com.example.apihub.service;

import java.io.IOException;
import java.io.InputStream;

import org.apache.http.HttpEntity;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class WeatherService {

    private static final Logger log = LoggerFactory.getLogger(WeatherService.class);
    private final CloseableHttpClient httpClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public WeatherService(CloseableHttpClient httpClient,
                          @Value("${apihub.weather.base-url}") String baseUrl) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
    }

    public JsonNode getWeather(String city) throws IOException {
        HttpGet request = new HttpGet(baseUrl + "/" + city + "?format=j1");

        return httpClient.execute(request, response -> {
            int status = response.getStatusLine().getStatusCode();
            if (status >= 300) {
                throw new ClientProtocolException(
                        "Weather API error: " + response.getStatusLine().getReasonPhrase());
            }
            HttpEntity entity = response.getEntity();
            if (entity == null) {
                return null;
            }
            try (InputStream is = entity.getContent()) {
                return objectMapper.readTree(is);
            }
        });
    }
}
