package com.example.apihub.service;

import java.io.IOException;
import java.io.InputStream;
import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.EntityTemplate;
import org.apache.http.impl.client.CloseableHttpClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class EchoService {

    private static final Logger log = LoggerFactory.getLogger(EchoService.class);
    private final CloseableHttpClient httpClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public EchoService(CloseableHttpClient httpClient,
                       @Value("${apihub.echo.base-url}") String baseUrl) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
    }

    public JsonNode echo(Map<String, Object> payload) throws IOException {
        HttpPost request = new HttpPost(baseUrl + "/post");

        EntityTemplate entity = new EntityTemplate(outstream -> {
            objectMapper.writeValue(outstream, payload);
            outstream.flush();
        });
        entity.setContentType(ContentType.APPLICATION_JSON.toString());
        request.setEntity(entity);

        return httpClient.execute(request, response -> {
            int status = response.getStatusLine().getStatusCode();
            if (status >= 300) {
                throw new ClientProtocolException(
                        "Echo API error: " + response.getStatusLine().getReasonPhrase());
            }
            HttpEntity responseEntity = response.getEntity();
            if (responseEntity == null) {
                return null;
            }
            try (InputStream is = responseEntity.getContent()) {
                return objectMapper.readTree(is);
            }
        });
    }
}
