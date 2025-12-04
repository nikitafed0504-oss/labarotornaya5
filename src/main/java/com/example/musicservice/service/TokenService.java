package com.example.musicservice.service;

import com.example.musicservice.model.SessionStatus;
import com.example.musicservice.model.User;
import com.example.musicservice.model.UserSession;
import com.example.musicservice.repository.UserRepository;
import com.example.musicservice.repository.UserSessionRepository;
import com.example.musicservice.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class TokenService {

    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final UserSessionRepository userSessionRepository;

    @Transactional
    public Map<String, String> createTokenPair(User user, String userAgent, String ipAddress) {
        // Генерируем уникальные ID для токенов
        String refreshTokenId = UUID.randomUUID().toString();
        String accessTokenId = UUID.randomUUID().toString();

        // Создаем токены
        String accessToken = jwtTokenProvider.generateAccessToken(user, accessTokenId);
        String refreshToken = jwtTokenProvider.generateRefreshToken(user, refreshTokenId);

        // Создаем сессию
        UserSession session = new UserSession();
        session.setUser(user);
        session.setRefreshTokenId(refreshTokenId);
        session.setAccessTokenId(accessTokenId);
        session.setUserAgent(userAgent);
        session.setIpAddress(ipAddress);

        // Устанавливаем дату истечения
        LocalDateTime expiresAt = LocalDateTime.now().plusSeconds(
                jwtTokenProvider.getClaims(refreshToken).getExpiration().getTime() / 1000);
        session.setExpiresAt(expiresAt);

        userSessionRepository.save(session);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", accessToken);
        tokens.put("refreshToken", refreshToken);
        tokens.put("tokenType", "Bearer");

        log.info("Created new session for user: {}", user.getUsername());

        return tokens;
    }

    @Transactional
    public Map<String, String> refreshTokenPair(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }

        if (!jwtTokenProvider.isRefreshToken(refreshToken)) {
            throw new IllegalArgumentException("Not a refresh token");
        }

        String refreshTokenId = jwtTokenProvider.getTokenId(refreshToken);

        // Находим сессию
        UserSession session = userSessionRepository.findByRefreshTokenId(refreshTokenId)
                .orElseThrow(() -> new IllegalArgumentException("Session not found"));

        if (!session.isActive()) {
            throw new IllegalStateException("Session is not active");
        }

        if (!session.getStatus().equals(SessionStatus.ACTIVE)) {
            throw new IllegalStateException("Session status is not ACTIVE");
        }

        // Получаем пользователя
        User user = session.getUser();

        // Генерируем новые токены
        String newRefreshTokenId = UUID.randomUUID().toString();
        String newAccessTokenId = UUID.randomUUID().toString();

        String newAccessToken = jwtTokenProvider.generateAccessToken(user, newAccessTokenId);
        String newRefreshToken = jwtTokenProvider.generateRefreshToken(user, newRefreshTokenId);

        // Обновляем сессию
        session.refresh(newRefreshTokenId, newAccessTokenId);

        // Обновляем дату истечения
        LocalDateTime newExpiresAt = LocalDateTime.now().plusSeconds(
                jwtTokenProvider.getClaims(newRefreshToken).getExpiration().getTime() / 1000);
        session.setExpiresAt(newExpiresAt);

        userSessionRepository.save(session);

        Map<String, String> tokens = new HashMap<>();
        tokens.put("accessToken", newAccessToken);
        tokens.put("refreshToken", newRefreshToken);
        tokens.put("tokenType", "Bearer");

        return tokens;
    }

    @Transactional
    public void logoutUser(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            return;
        }

        String refreshTokenId = jwtTokenProvider.getTokenId(refreshToken);

        userSessionRepository.findByRefreshTokenId(refreshTokenId)
                .ifPresent(session -> {
                    session.logout();
                    userSessionRepository.save(session);
                    log.info("User logged out: {}", session.getUser().getUsername());
                });
    }

    @Transactional
    public void revokeSession(String refreshToken) {
        if (!jwtTokenProvider.validateToken(refreshToken)) {
            return;
        }

        String refreshTokenId = jwtTokenProvider.getTokenId(refreshToken);

        userSessionRepository.findByRefreshTokenId(refreshTokenId)
                .ifPresent(session -> {
                    session.revoke();
                    userSessionRepository.save(session);
                });
    }

    @Transactional(readOnly = true)
    public boolean validateAccessToken(String accessToken) {
        if (!jwtTokenProvider.validateToken(accessToken)) {
            return false;
        }

        if (!jwtTokenProvider.isAccessToken(accessToken)) {
            return false;
        }

        String accessTokenId = jwtTokenProvider.getTokenId(accessToken);

        return userSessionRepository.findByAccessTokenId(accessTokenId)
                .map(session -> session.isActive() &&
                        session.getStatus().equals(SessionStatus.ACTIVE))
                .orElse(false);
    }

    @Transactional
    public void cleanupExpiredSessions() {
        int expiredCount = userSessionRepository.expireSessions(LocalDateTime.now());
        log.info("Cleaned up {} expired sessions", expiredCount);
    }
}