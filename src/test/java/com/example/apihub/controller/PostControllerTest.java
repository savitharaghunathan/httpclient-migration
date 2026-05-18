package com.example.apihub.controller;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.example.apihub.service.PostService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(PostController.class)
class PostControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PostService postService;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void getPosts_returnsPostsArray() throws Exception {
        ArrayNode posts = objectMapper.createArrayNode();
        posts.addObject()
                .put("userId", 1)
                .put("id", 1)
                .put("title", "Introduction to Spring Boot")
                .put("body", "Spring Boot makes it easy to create stand-alone applications.");
        posts.addObject()
                .put("userId", 1)
                .put("id", 2)
                .put("title", "Getting Started with REST APIs")
                .put("body", "REST APIs provide a standard way to interact with web services.");

        when(postService.getPosts(1)).thenReturn(posts);

        mockMvc.perform(get("/api/posts").param("userId", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Introduction to Spring Boot"))
                .andExpect(jsonPath("$[1].title").value("Getting Started with REST APIs"))
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void getPosts_usesDefaultUserId() throws Exception {
        ArrayNode posts = objectMapper.createArrayNode();
        when(postService.getPosts(1)).thenReturn(posts);

        mockMvc.perform(get("/api/posts"))
                .andExpect(status().isOk());

        verify(postService).getPosts(1);
    }

    @Test
    void createPost_returns201WithCreatedPost() throws Exception {
        ObjectNode createdPost = objectMapper.createObjectNode();
        createdPost.put("id", 101);
        createdPost.put("title", "My New Article");
        createdPost.put("body", "This article covers the basics of API design.");

        when(postService.createPost(eq("My New Article"), eq("This article covers the basics of API design.")))
                .thenReturn(createdPost);

        String requestBody = "{\"title\":\"My New Article\",\"body\":\"This article covers the basics of API design.\"}";

        mockMvc.perform(post("/api/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(101))
                .andExpect(jsonPath("$.title").value("My New Article"));
    }
}
