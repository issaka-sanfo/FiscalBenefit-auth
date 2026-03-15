package com.fiscalbenefit.auth.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class RefreshToken {

    private UUID id;
    private String token;
    private UUID userId;
    private LocalDateTime expiresAt;
    private boolean revoked;
    private LocalDateTime createdAt;

    private RefreshToken() {
    }

    public static RefreshToken create(String token, UUID userId, LocalDateTime expiresAt) {
        RefreshToken rt = new RefreshToken();
        rt.id = UUID.randomUUID();
        rt.token = token;
        rt.userId = userId;
        rt.expiresAt = expiresAt;
        rt.revoked = false;
        rt.createdAt = LocalDateTime.now();
        return rt;
    }

    public static RefreshToken reconstitute(UUID id, String token, UUID userId,
                                             LocalDateTime expiresAt, boolean revoked,
                                             LocalDateTime createdAt) {
        RefreshToken rt = new RefreshToken();
        rt.id = id;
        rt.token = token;
        rt.userId = userId;
        rt.expiresAt = expiresAt;
        rt.revoked = revoked;
        rt.createdAt = createdAt;
        return rt;
    }

    public void revoke() {
        this.revoked = true;
    }

    public boolean isExpired() {
        return LocalDateTime.now().isAfter(expiresAt);
    }

    public boolean isValid() {
        return !revoked && !isExpired();
    }

    public UUID getId() { return id; }
    public String getToken() { return token; }
    public UUID getUserId() { return userId; }
    public LocalDateTime getExpiresAt() { return expiresAt; }
    public boolean isRevoked() { return revoked; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}
