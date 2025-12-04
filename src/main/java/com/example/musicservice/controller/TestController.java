package com.example.musicservice.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class TestController {

    @GetMapping("/api/simple-check")
    public Map<String, String> simpleCheck() {
        return Map.of(
                "message", "Simple check works",
                "status", "OK",
                "timestamp", String.valueOf(System.currentTimeMillis())
        );
    }

    @GetMapping("/api/test-jwt")
    public Map<String, String> testJwt() {
        return Map.of(
                "message", "Test JWT endpoint",
                "note", "This endpoint requires authentication"
        );
    }
}