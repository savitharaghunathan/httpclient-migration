package com.example.apihub.service;

import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.LinkedHashMap;
import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.utils.URIBuilder;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.util.EntityUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class PostService {

    private static final Logger log = LoggerFactory.getLogger(PostService.class);
    private final CloseableHttpClient httpClient;
    private final String baseUrl;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public PostService(CloseableHttpClient httpClient,
                       @Value("${apihub.posts.base-url}") String baseUrl) {
        this.httpClient = httpClient;
        this.baseUrl = baseUrl;
    }

    public JsonNode getPosts(int userId) throws IOException, URISyntaxException {
        URI uri = new URIBuilder(baseUrl + "/posts")
                .addParameter("userId", String.valueOf(userId))
                .build();

        HttpGet request = new HttpGet(uri);
        CloseableHttpResponse response = httpClient.execute(request);
        try {
            int status = response.getStatusLine().getStatusCode();
            if (status >= 300) {
                throw new ClientProtocolException("Posts API error: " + status);
            }
            String body = EntityUtils.toString(response.getEntity());
            return objectMapper.readTree(body);
        } finally {
            response.close();
        }
    }

    public JsonNode createPost(String title, String body) throws IOException {
        HttpPost request = new HttpPost(baseUrl + "/posts");

        Map<String, String> postData = new LinkedHashMap<>();
        postData.put("title", title);
        postData.put("body", body);

        String json = objectMapper.writeValueAsString(postData);
        request.setEntity(new StringEntity(json, ContentType.APPLICATION_JSON));

        CloseableHttpResponse response = httpClient.execute(request);
        try {
            int status = response.getStatusLine().getStatusCode();
            if (status >= 300) {
                throw new ClientProtocolException("Create post error: " + status);
            }
            HttpEntity entity = response.getEntity();
            String responseBody = EntityUtils.toString(entity);
            return objectMapper.readTree(responseBody);
        } finally {
            response.close();
        }
    }
}
