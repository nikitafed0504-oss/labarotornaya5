package com.example.musicservice.repository;

import com.example.musicservice.model.SessionStatus;
import com.example.musicservice.model.UserSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserSessionRepository extends JpaRepository<UserSession, Long> {
    Optional<UserSession> findByRefreshTokenId(String refreshTokenId);
    Optional<UserSession> findByAccessTokenId(String accessTokenId);

    List<UserSession> findByUserIdAndStatus(Long userId, SessionStatus status);

    @Query("SELECT us FROM UserSession us WHERE us.user.id = :userId AND us.status = 'ACTIVE'")
    List<UserSession> findActiveSessionsByUserId(@Param("userId") Long userId);

    @Modifying
    @Query("UPDATE UserSession us SET us.status = 'EXPIRED' WHERE us.expiresAt < :now AND us.status = 'ACTIVE'")
    int expireSessions(@Param("now") LocalDateTime now);

    @Modifying
    @Query("UPDATE UserSession us SET us.status = 'REVOKED' WHERE us.user.id = :userId AND us.status = 'ACTIVE'")
    int revokeAllActiveSessions(@Param("userId") Long userId);

    boolean existsByRefreshTokenIdAndStatus(String refreshTokenId, SessionStatus status);
}