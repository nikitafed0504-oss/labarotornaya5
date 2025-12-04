package com.example.musicservice.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "jwt")
public class JwtProperties {
    private String secret = "your-secret-key-change-in-production-with-at-least-256-bits";
    private long accessTokenExpiration = 900000; // 15 минут в миллисекундах
    private long refreshTokenExpiration = 604800000; // 7 дней в миллисекундах
    private String issuer = "music-service";
}