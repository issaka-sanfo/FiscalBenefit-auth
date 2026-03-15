package com.fiscalbenefit.auth.application.usecase;

import com.fiscalbenefit.auth.domain.port.PasswordHasher;
import com.fiscalbenefit.auth.domain.port.RefreshTokenRepository;
import com.fiscalbenefit.auth.domain.port.TokenBlacklistRepository;
import com.fiscalbenefit.auth.domain.port.TokenProvider;
import com.fiscalbenefit.auth.domain.port.UserRepository;
import com.fiscalbenefit.auth.domain.service.AuthDomainService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ValidateTokenUseCaseTest {

    @Mock private TokenProvider tokenProvider;
    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private TokenBlacklistRepository tokenBlacklistRepository;
    @Mock private PasswordHasher passwordHasher;

    private ValidateTokenUseCase validateTokenUseCase;

    @BeforeEach
    void setUp() {
        AuthDomainService authDomainService = new AuthDomainService(
                userRepository, refreshTokenRepository, tokenBlacklistRepository,
                passwordHasher, tokenProvider);
        validateTokenUseCase = new ValidateTokenUseCase(tokenProvider, authDomainService);
    }

    @Test
    void shouldReturnValidForValidToken() {
        UUID userId = UUID.randomUUID();
        when(tokenProvider.validateToken("valid-token")).thenReturn(true);
        when(tokenProvider.extractJti("valid-token")).thenReturn("jti-123");
        when(tokenBlacklistRepository.isBlacklisted("jti-123")).thenReturn(false);
        when(tokenProvider.extractEmail("valid-token")).thenReturn("john@example.com");
        when(tokenProvider.extractUserId("valid-token")).thenReturn(userId);

        var result = validateTokenUseCase.execute("valid-token");

        assertThat(result.valid()).isTrue();
        assertThat(result.email()).isEqualTo("john@example.com");
        assertThat(result.userId()).isEqualTo(userId.toString());
    }

    @Test
    void shouldReturnInvalidForExpiredToken() {
        when(tokenProvider.validateToken("expired-token")).thenReturn(false);

        var result = validateTokenUseCase.execute("expired-token");

        assertThat(result.valid()).isFalse();
        assertThat(result.email()).isNull();
    }

    @Test
    void shouldReturnInvalidForBlacklistedToken() {
        when(tokenProvider.validateToken("blacklisted-token")).thenReturn(true);
        when(tokenProvider.extractJti("blacklisted-token")).thenReturn("jti-456");
        when(tokenBlacklistRepository.isBlacklisted("jti-456")).thenReturn(true);

        var result = validateTokenUseCase.execute("blacklisted-token");

        assertThat(result.valid()).isFalse();
    }
}
