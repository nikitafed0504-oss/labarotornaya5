package com.example.musicservice.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/debug-headers")
public class DebugController {

    @GetMapping("/all")
    public Map<String, Object> getAllHeaders(HttpServletRequest request) {
        Map<String, Object> result = new HashMap<>();

        // Все заголовки
        Enumeration<String> headerNames = request.getHeaderNames();
        Map<String, String> headers = new HashMap<>();
        if (headerNames != null) {
            while (headerNames.hasMoreElements()) {
                String headerName = headerNames.nextElement();
                headers.put(headerName, request.getHeader(headerName));
            }
        }
        result.put("headers", headers);

        // Authorization отдельно
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null) {
            authHeader = request.getHeader("authorization");
        }
        result.put("authorizationHeader", authHeader);
        result.put("hasAuthorization", authHeader != null);
        result.put("startsWithBearer", authHeader != null && authHeader.startsWith("Bearer "));

        // Информация о запросе
        result.put("method", request.getMethod());
        result.put("uri", request.getRequestURI());

        return result;
    }

    @PostMapping("/test-post")
    public Map<String, Object> testPost(@RequestBody Map<String, String> body,
                                        HttpServletRequest request) {
        Map<String, Object> result = getAllHeaders(request);
        result.put("body", body);
        return result;
    }
}