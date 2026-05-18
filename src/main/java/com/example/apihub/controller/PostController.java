package com.example.apihub.controller;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.apihub.service.PostService;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/posts")
public class PostController {

    private final PostService postService;

    public PostController(PostService postService) {
        this.postService = postService;
    }

    @GetMapping
    public ResponseEntity<JsonNode> getPosts(
            @RequestParam(defaultValue = "1") int userId) throws IOException, URISyntaxException {
        JsonNode posts = postService.getPosts(userId);
        return ResponseEntity.ok(posts);
    }

    @PostMapping
    public ResponseEntity<JsonNode> createPost(@RequestBody Map<String, String> body)
            throws IOException {
        JsonNode result = postService.createPost(body.get("title"), body.get("body"));
        return ResponseEntity.status(201).body(result);
    }
}
