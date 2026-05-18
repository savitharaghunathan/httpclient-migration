package com.example.apihub.model;

import com.fasterxml.jackson.databind.JsonNode;

public class AggregateResponse {

    private JsonNode weather;
    private JsonNode posts;
    private JsonNode echo;
    private String error;

    public AggregateResponse() {
    }

    public JsonNode getWeather() {
        return weather;
    }

    public void setWeather(JsonNode weather) {
        this.weather = weather;
    }

    public JsonNode getPosts() {
        return posts;
    }

    public void setPosts(JsonNode posts) {
        this.posts = posts;
    }

    public JsonNode getEcho() {
        return echo;
    }

    public void setEcho(JsonNode echo) {
        this.echo = echo;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }
}
