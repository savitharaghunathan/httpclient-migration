package com.example.apihub.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.apihub.model.AggregateResponse;
import com.example.apihub.service.AggregatorService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AggregateController.class)
class AggregateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AggregatorService aggregatorService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void aggregate_returnsAllSections() throws Exception {
        AggregateResponse response = new AggregateResponse();

        ObjectNode weather = objectMapper.createObjectNode();
        weather.putArray("current_condition").addObject()
                .put("temp_C", "20")
                .put("humidity", "55");
        response.setWeather(weather);

        ArrayNode posts = objectMapper.createArrayNode();
        posts.addObject()
                .put("id", 1)
                .put("title", "Understanding HTTP Client Migration");
        response.setPosts(posts);

        ObjectNode echo = objectMapper.createObjectNode();
        echo.put("data", "{\"source\":\"aggregator\"}");
        response.setEcho(echo);

        when(aggregatorService.aggregate("London", 1)).thenReturn(response);

        mockMvc.perform(get("/api/aggregate")
                        .param("city", "London")
                        .param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weather.current_condition[0].temp_C").value("20"))
                .andExpect(jsonPath("$.posts[0].title").value("Understanding HTTP Client Migration"))
                .andExpect(jsonPath("$.echo.data").exists());
    }

    @Test
    void aggregate_usesDefaultParameters() throws Exception {
        AggregateResponse response = new AggregateResponse();
        when(aggregatorService.aggregate("London", 1)).thenReturn(response);

        mockMvc.perform(get("/api/aggregate"))
                .andExpect(status().isOk());

        verify(aggregatorService).aggregate("London", 1);
    }

    @Test
    void aggregate_handlesPartialResults() throws Exception {
        AggregateResponse response = new AggregateResponse();
        ArrayNode posts = objectMapper.createArrayNode();
        posts.addObject().put("id", 1).put("title", "Only posts available");
        response.setPosts(posts);

        when(aggregatorService.aggregate("Paris", 2)).thenReturn(response);

        mockMvc.perform(get("/api/aggregate")
                        .param("city", "Paris")
                        .param("userId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.weather").doesNotExist())
                .andExpect(jsonPath("$.posts[0].title").value("Only posts available"))
                .andExpect(jsonPath("$.echo").doesNotExist());
    }
}
