package com.fiscalbenefit.auth.domain.port;

import com.fiscalbenefit.auth.domain.model.User;

import java.util.List;
import java.util.UUID;

public interface TokenProvider {
    String generateAccessToken(User user);
    String generateRefreshToken(User user);
    boolean validateToken(String token);
    String extractEmail(String token);
    UUID extractUserId(String token);
    String extractJti(String token);
    List<String> extractRoles(String token);
    long getAccessTokenExpirationMs();
    long getRefreshTokenExpirationMs();
}
