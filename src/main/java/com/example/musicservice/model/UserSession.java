package com.example.musicservice.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "user_sessions")
public class UserSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @NotBlank
    @Column(name = "refresh_token_id", nullable = false, unique = true)
    private String refreshTokenId;

    @NotBlank
    @Column(name = "access_token_id", nullable = false)
    private String accessTokenId;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SessionStatus status = SessionStatus.ACTIVE;

    @Column(name = "user_agent")
    private String userAgent;

    @Column(name = "ip_address")
    private String ipAddress;

    @NotNull
    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "expires_at", nullable = false)
    private LocalDateTime expiresAt;

    @Column(name = "refreshed_at")
    private LocalDateTime refreshedAt;

    @Column(name = "revoked_at")
    private LocalDateTime revokedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public boolean isActive() {
        return status == SessionStatus.ACTIVE &&
                LocalDateTime.now().isBefore(expiresAt);
    }

    public void refresh(String newRefreshTokenId, String newAccessTokenId) {
        this.refreshedAt = LocalDateTime.now();
        this.refreshTokenId = newRefreshTokenId;
        this.accessTokenId = newAccessTokenId;
        this.status = SessionStatus.REFRESHED;
    }

    public void revoke() {
        this.revokedAt = LocalDateTime.now();
        this.status = SessionStatus.REVOKED;
    }

    public void expire() {
        this.status = SessionStatus.EXPIRED;
    }

    public void logout() {
        this.revokedAt = LocalDateTime.now();
        this.status = SessionStatus.LOGGED_OUT;
    }
}