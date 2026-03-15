package com.fiscalbenefit.auth.domain.service;

import com.fiscalbenefit.auth.domain.exception.InvalidTokenException;
import com.fiscalbenefit.auth.domain.exception.UserAlreadyExistsException;
import com.fiscalbenefit.auth.domain.model.AuthTokens;
import com.fiscalbenefit.auth.domain.model.RefreshToken;
import com.fiscalbenefit.auth.domain.model.Role;
import com.fiscalbenefit.auth.domain.model.User;
import com.fiscalbenefit.auth.domain.port.PasswordHasher;
import com.fiscalbenefit.auth.domain.port.RefreshTokenRepository;
import com.fiscalbenefit.auth.domain.port.TokenBlacklistRepository;
import com.fiscalbenefit.auth.domain.port.TokenProvider;
import com.fiscalbenefit.auth.domain.port.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthDomainServiceTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private TokenBlacklistRepository tokenBlacklistRepository;
    @Mock private PasswordHasher passwordHasher;
    @Mock private TokenProvider tokenProvider;

    private AuthDomainService authDomainService;

    @BeforeEach
    void setUp() {
        authDomainService = new AuthDomainService(
                userRepository, refreshTokenRepository, tokenBlacklistRepository,
                passwordHasher, tokenProvider);
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        when(userRepository.existsByEmail("test@example.com")).thenReturn(false);
        when(passwordHasher.hash("password")).thenReturn("$2a$12$hashed");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        User user = authDomainService.registerUser("test@example.com", "password", "Test", "User");

        assertThat(user.getEmail()).isEqualTo("test@example.com");
        assertThat(user.getRoles()).contains(Role.USER);
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowWhenRegisteringDuplicateEmail() {
        when(userRepository.existsByEmail("dup@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authDomainService.registerUser("dup@example.com", "pass", "A", "B"))
                .isInstanceOf(UserAlreadyExistsException.class);
    }

    @Test
    void shouldRefreshTokenSuccessfully() {
        UUID userId = UUID.randomUUID();
        RefreshToken refreshToken = RefreshToken.create("old-refresh", userId, LocalDateTime.now().plusDays(7));
        User user = User.reconstitute(userId, "john@example.com", "$2a$12$h",
                "John", "Doe", true, Set.of(Role.USER),
                LocalDateTime.now(), LocalDateTime.now());

        when(refreshTokenRepository.findByToken("old-refresh")).thenReturn(Optional.of(refreshToken));
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(refreshTokenRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        when(tokenProvider.generateAccessToken(user)).thenReturn("new-access");
        when(tokenProvider.generateRefreshToken(user)).thenReturn("new-refresh");
        when(tokenProvider.getRefreshTokenExpirationMs()).thenReturn(604800000L);

        AuthTokens tokens = authDomainService.refreshAccessToken("old-refresh");

        assertThat(tokens.accessToken()).isEqualTo("new-access");
        assertThat(tokens.refreshToken()).isEqualTo("new-refresh");
        verify(refreshTokenRepository, times(2)).save(any());
    }

    @Test
    void shouldThrowWhenRefreshTokenNotFound() {
        when(refreshTokenRepository.findByToken("unknown")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authDomainService.refreshAccessToken("unknown"))
                .isInstanceOf(InvalidTokenException.class);
    }

    @Test
    void shouldBlacklistTokenOnLogout() {
        LocalDateTime expiry = LocalDateTime.now().plusHours(1);
        RefreshToken rt = RefreshToken.create("refresh-token", UUID.randomUUID(), LocalDateTime.now().plusDays(7));

        when(refreshTokenRepository.findByToken("refresh-token")).thenReturn(Optional.of(rt));
        when(refreshTokenRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        authDomainService.logout("jti-123", expiry, "refresh-token");

        verify(tokenBlacklistRepository).blacklist("jti-123", expiry);
        verify(refreshTokenRepository).save(any());
    }

    @Test
    void shouldCheckTokenBlacklist() {
        when(tokenBlacklistRepository.isBlacklisted("jti-1")).thenReturn(true);
        when(tokenBlacklistRepository.isBlacklisted("jti-2")).thenReturn(false);

        assertThat(authDomainService.isTokenBlacklisted("jti-1")).isTrue();
        assertThat(authDomainService.isTokenBlacklisted("jti-2")).isFalse();
    }
}
