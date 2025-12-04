package com.example.musicservice.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HealthController {

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "music-service");
    }

    @GetMapping("/")
    public Map<String, String> home() {
        return Map.of(
                "message", "Music Streaming Service API",
                "version", "1.0.0",
                "endpoints",
                """
                Available endpoints:
                - GET  /health                    : Health check
                - GET  /h2-console               : H2 Database Console (for development)
                - POST /api/auth/login           : Login
                - POST /api/auth/register        : Register
                - POST /api/auth/refresh         : Refresh token
                - POST /api/auth/logout          : Logout
                - GET  /api/artists              : Get all artists (authenticated)
                - GET  /api/decode/token         : Decode JWT token
                - GET  /api/simple-check         : Simple check
                """
        );
    }
}