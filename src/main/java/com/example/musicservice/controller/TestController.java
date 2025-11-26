package com.example.musicservice.controller;

import com.example.musicservice.model.User;
import com.example.musicservice.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class TestController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @GetMapping("/")
    public String home() {
        return "Welcome to Music Streaming API!";
    }

    @GetMapping("/health")
    public Map<String, Object> health() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        return Map.of(
                "status", "UP",
                "service", "Music Streaming API",
                "authenticated", authentication != null && authentication.isAuthenticated() &&
                        !authentication.getName().equals("anonymousUser"),
                "username", authentication != null ? authentication.getName() : "anonymous",
                "authorities", authentication != null ?
                        authentication.getAuthorities().stream().map(Object::toString).toList() :
                        List.of()
        );
    }

    @GetMapping("/api/test")
    public Map<String, Object> test() {
        Map<String, Object> result = new HashMap<>();

        List<User> users = userRepository.findAll();
        result.put("totalUsers", users.size());

        List<Map<String, Object>> userList = users.stream().map(user -> {
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("id", user.getId());
            userMap.put("username", user.getUsername());
            userMap.put("email", user.getEmail());
            userMap.put("roles", user.getRoles());
            userMap.put("passwordHash", user.getPassword());

            // Проверка пароля
            boolean passwordMatch = passwordEncoder.matches("123456", user.getPassword());
            userMap.put("passwordCheck", Map.of(
                    "testPassword", "123456",
                    "matches", passwordMatch
            ));

            return userMap;
        }).toList();

        result.put("users", userList);
        result.put("message", "Тестовый эндпоинт работает!");

        return result;
    }

    @GetMapping("/api/generate-passwords")
    public Map<String, Object> generatePasswords() {
        String password = "123456";

        Map<String, Object> result = new HashMap<>();
        result.put("password", password);
        result.put("bcryptHash", passwordEncoder.encode(password));
        result.put("note", "Используйте этот хеш в data.sql");

        return result;
    }

    @GetMapping("/api/simple-password")
    public Map<String, String> simplePassword() {
        String rawPassword = "123456";
        String encodedPassword = passwordEncoder.encode(rawPassword);

        return Map.of(
                "rawPassword", rawPassword,
                "encodedPassword", encodedPassword,
                "note", "Используйте этот хеш в data.sql"
        );
    }
}