package com.example.apihub.controller;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.apihub.service.AuthService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.http.client.ClientProtocolException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(AuthController.class)
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void login_returnsAuthenticationResult() throws Exception {
        ObjectNode loginResult = objectMapper.createObjectNode();
        loginResult.put("status", "authenticated");
        loginResult.put("user", "testuser");

        when(authService.login()).thenReturn(loginResult);

        mockMvc.perform(post("/api/auth/login"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("authenticated"))
                .andExpect(jsonPath("$.user").value("testuser"));
    }

    @Test
    void getSecureData_returnsProtectedContent() throws Exception {
        ObjectNode secureData = objectMapper.createObjectNode();
        secureData.put("data", "confidential-report");
        secureData.put("message", "Access granted to protected resource");

        when(authService.getSecureData()).thenReturn(secureData);

        mockMvc.perform(get("/api/auth/session"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").value("confidential-report"))
                .andExpect(jsonPath("$.message").value("Access granted to protected resource"));
    }

    @Test
    void getSecureData_propagatesAuthFailure() throws Exception {
        when(authService.getSecureData())
                .thenThrow(new ClientProtocolException("Secure request failed: 401"));

        assertThrows(Exception.class, () ->
                mockMvc.perform(get("/api/auth/session")),
                "Should propagate authentication errors");
    }
}
