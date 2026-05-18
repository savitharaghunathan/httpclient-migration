package com.example.apihub.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.apihub.service.EchoService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(EchoController.class)
class EchoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private EchoService echoService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void echo_returnsEchoedPayload() throws Exception {
        ObjectNode echoResponse = objectMapper.createObjectNode();
        echoResponse.put("data", "{\"message\":\"Hello from the echo service\"}");
        echoResponse.putObject("headers").put("Content-Type", "application/json");

        when(echoService.echo(any())).thenReturn(echoResponse);

        String requestBody = "{\"message\":\"Hello from the echo service\"}";

        mockMvc.perform(post("/api/echo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists())
                .andExpect(jsonPath("$.headers.Content-Type").value("application/json"));
    }

    @Test
    void echo_handlesComplexPayload() throws Exception {
        ObjectNode echoResponse = objectMapper.createObjectNode();
        echoResponse.put("data", "{\"user\":\"Alice\",\"action\":\"login\",\"timestamp\":1234567890}");

        when(echoService.echo(any())).thenReturn(echoResponse);

        String requestBody = "{\"user\":\"Alice\",\"action\":\"login\",\"timestamp\":1234567890}";

        mockMvc.perform(post("/api/echo")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").exists());
    }
}
