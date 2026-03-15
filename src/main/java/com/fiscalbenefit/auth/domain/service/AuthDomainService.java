package com.fiscalbenefit.auth.domain.service;

import com.fiscalbenefit.auth.domain.exception.InvalidCredentialsException;
import com.fiscalbenefit.auth.domain.exception.InvalidTokenException;
import com.fiscalbenefit.auth.domain.exception.UserAlreadyExistsException;
import com.fiscalbenefit.auth.domain.exception.UserDisabledException;
import com.fiscalbenefit.auth.domain.model.AuthTokens;
import com.fiscalbenefit.auth.domain.model.RefreshToken;
import com.fiscalbenefit.auth.domain.model.User;
import com.fiscalbenefit.auth.domain.port.PasswordHasher;
import com.fiscalbenefit.auth.domain.port.RefreshTokenRepository;
import com.fiscalbenefit.auth.domain.port.TokenBlacklistRepository;
import com.fiscalbenefit.auth.domain.port.TokenProvider;
import com.fiscalbenefit.auth.domain.port.UserRepository;

import java.time.LocalDateTime;

public class AuthDomainService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenBlacklistRepository tokenBlacklistRepository;
    private final PasswordHasher passwordHasher;
    private final TokenProvider tokenProvider;

    public AuthDomainService(UserRepository userRepository,
                             RefreshTokenRepository refreshTokenRepository,
                             TokenBlacklistRepository tokenBlacklistRepository,
                             PasswordHasher passwordHasher,
                             TokenProvider tokenProvider) {
        this.userRepository = userRepository;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenBlacklistRepository = tokenBlacklistRepository;
        this.passwordHasher = passwordHasher;
        this.tokenProvider = tokenProvider;
    }

    public User registerUser(String email, String rawPassword, String firstName, String lastName) {
        if (userRepository.existsByEmail(email)) {
            throw new UserAlreadyExistsException("User with email " + email + " already exists");
        }
        String hashedPassword = passwordHasher.hash(rawPassword);
        User user = User.create(email, hashedPassword, firstName, lastName);
        return userRepository.save(user);
    }

    public AuthTokens authenticate(String email, String rawPassword) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new InvalidCredentialsException("Invalid email or password"));

        if (!user.isEnabled()) {
            throw new UserDisabledException("User account is disabled");
        }

        if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid email or password");
        }

        return generateTokens(user);
    }

    public AuthTokens refreshAccessToken(String refreshTokenValue) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(refreshTokenValue)
                .orElseThrow(() -> new InvalidTokenException("Invalid refresh token"));

        if (!refreshToken.isValid()) {
            throw new InvalidTokenException("Refresh token is expired or revoked");
        }

        User user = userRepository.findById(refreshToken.getUserId())
                .orElseThrow(() -> new InvalidTokenException("User not found"));

        refreshToken.revoke();
        refreshTokenRepository.save(refreshToken);

        return generateTokens(user);
    }

    public void logout(String accessTokenJti, LocalDateTime accessTokenExpiry, String refreshTokenValue) {
        tokenBlacklistRepository.blacklist(accessTokenJti, accessTokenExpiry);

        refreshTokenRepository.findByToken(refreshTokenValue)
                .ifPresent(rt -> {
                    rt.revoke();
                    refreshTokenRepository.save(rt);
                });
    }

    public boolean isTokenBlacklisted(String jti) {
        return tokenBlacklistRepository.isBlacklisted(jti);
    }

    private AuthTokens generateTokens(User user) {
        String accessToken = tokenProvider.generateAccessToken(user);
        String refreshTokenValue = tokenProvider.generateRefreshToken(user);

        long refreshExpMs = tokenProvider.getRefreshTokenExpirationMs();
        LocalDateTime expiresAt = LocalDateTime.now().plusNanos(refreshExpMs * 1_000_000);

        RefreshToken refreshToken = RefreshToken.create(refreshTokenValue, user.getId(), expiresAt);
        refreshTokenRepository.save(refreshToken);

        return new AuthTokens(accessToken, refreshTokenValue);
    }
}
