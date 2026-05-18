package com.example.apihub.service;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.example.apihub.model.AggregateResponse;
import com.fasterxml.jackson.databind.JsonNode;

@Service
public class AggregatorService {

    private static final Logger log = LoggerFactory.getLogger(AggregatorService.class);
    private final WeatherService weatherService;
    private final PostService postService;
    private final EchoService echoService;
    private final ExecutorService executorService = Executors.newFixedThreadPool(3);

    public AggregatorService(WeatherService weatherService,
                             PostService postService,
                             EchoService echoService) {
        this.weatherService = weatherService;
        this.postService = postService;
        this.echoService = echoService;
    }

    public AggregateResponse aggregate(String city, int userId) {
        AggregateResponse response = new AggregateResponse();

        Callable<JsonNode> weatherCall = () -> weatherService.getWeather(city);
        Callable<JsonNode> postsCall = () -> postService.getPosts(userId);

        Map<String, Object> echoPayload = new LinkedHashMap<>();
        echoPayload.put("source", "aggregator");
        echoPayload.put("city", city);
        echoPayload.put("userId", userId);
        Callable<JsonNode> echoCall = () -> echoService.echo(echoPayload);

        Future<JsonNode> weatherFuture = executorService.submit(weatherCall);
        Future<JsonNode> postsFuture = executorService.submit(postsCall);
        Future<JsonNode> echoFuture = executorService.submit(echoCall);

        try {
            response.setWeather(weatherFuture.get(30, TimeUnit.SECONDS));
        } catch (Exception e) {
            log.error("Weather fetch failed", e);
        }

        try {
            response.setPosts(postsFuture.get(30, TimeUnit.SECONDS));
        } catch (Exception e) {
            log.error("Posts fetch failed", e);
        }

        try {
            response.setEcho(echoFuture.get(30, TimeUnit.SECONDS));
        } catch (Exception e) {
            log.error("Echo fetch failed", e);
        }

        return response;
    }
}
