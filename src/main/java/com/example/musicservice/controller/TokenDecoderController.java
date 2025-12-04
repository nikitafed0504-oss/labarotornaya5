package com.example.musicservice.controller;

import com.example.musicservice.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/decode")
@RequiredArgsConstructor
public class TokenDecoderController {

    private final JwtTokenProvider jwtTokenProvider;

    @PostMapping("/token")
    public Map<String, Object> decodeToken(@RequestBody Map<String, String> request) {
        String token = request.get("token");
        Map<String, Object> result = new HashMap<>();

        if (token == null || token.isEmpty()) {
            result.put("error", "Token is required");
            return result;
        }

        try {
            if (!jwtTokenProvider.validateToken(token)) {
                result.put("error", "Invalid token");
                return result;
            }

            Claims claims = jwtTokenProvider.getClaims(token);

            result.put("valid", true);
            result.put("subject", claims.getSubject());
            result.put("issuer", claims.getIssuer());
            result.put("issuedAt", claims.getIssuedAt());
            result.put("expiration", claims.getExpiration());
            result.put("expired", claims.getExpiration().before(new Date()));

            // Все claims
            Map<String, Object> allClaims = new HashMap<>();
            claims.forEach(allClaims::put);
            result.put("claims", allClaims);

            // Проверка типа токена
            result.put("tokenType", jwtTokenProvider.getTokenType(token));
            result.put("isAccessToken", jwtTokenProvider.isAccessToken(token));
            result.put("isRefreshToken", jwtTokenProvider.isRefreshToken(token));
            result.put("tokenId", jwtTokenProvider.getTokenId(token));
            result.put("userId", jwtTokenProvider.getUserId(token));
            result.put("username", jwtTokenProvider.getUsername(token));

        } catch (Exception e) {
            result.put("error", e.getMessage());
        }

        return result;
    }
}