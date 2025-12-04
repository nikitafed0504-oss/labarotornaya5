package com.example.musicservice.controller;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/test-auth")
public class TestAuthController {

    @GetMapping("/public")
    public Map<String, String> publicEndpoint() {
        return Map.of("message", "This is public endpoint");
    }

    @GetMapping("/check")
    public Map<String, Object> checkAuth() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        return Map.of(
                "authenticated", auth != null && auth.isAuthenticated(),
                "username", auth != null ? auth.getName() : "anonymous",
                "authorities", auth != null ? auth.getAuthorities() : "none",
                "message", "Auth check"
        );
    }

    @GetMapping("/protected")
    @PreAuthorize("hasRole('USER')")
    public Map<String, String> protectedEndpoint() {
        return Map.of("message", "This is protected endpoint - JWT works!");
    }
}