package com.fiscalbenefit.auth.application.usecase;

import com.fiscalbenefit.auth.domain.exception.InvalidCredentialsException;
import com.fiscalbenefit.auth.domain.exception.UserDisabledException;
import com.fiscalbenefit.auth.domain.model.AuthTokens;
import com.fiscalbenefit.auth.domain.model.Role;
import com.fiscalbenefit.auth.domain.model.User;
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

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LoginUseCaseTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private TokenBlacklistRepository tokenBlacklistRepository;
    @Mock private PasswordHasher passwordHasher;
    @Mock private TokenProvider tokenProvider;

    private LoginUseCase loginUseCase;

    @BeforeEach
    void setUp() {
        AuthDomainService authDomainService = new AuthDomainService(
                userRepository, refreshTokenRepository, tokenBlacklistRepository,
                passwordHasher, tokenProvider);
        loginUseCase = new LoginUseCase(authDomainService);
    }

    @Test
    void shouldLoginSuccessfully() {
        User user = User.reconstitute(
                UUID.randomUUID(), "john@example.com", "$2a$12$hashed",
                "John", "Doe", true, Set.of(Role.USER),
                LocalDateTime.now(), LocalDateTime.now());

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordHasher.matches("password123", "$2a$12$hashed")).thenReturn(true);
        when(tokenProvider.generateAccessToken(user)).thenReturn("access-token");
        when(tokenProvider.generateRefreshToken(user)).thenReturn("refresh-token");
        when(tokenProvider.getRefreshTokenExpirationMs()).thenReturn(604800000L);
        when(refreshTokenRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var command = new LoginUseCase.LoginCommand("john@example.com", "password123");

        AuthTokens tokens = loginUseCase.execute(command);

        assertThat(tokens.accessToken()).isEqualTo("access-token");
        assertThat(tokens.refreshToken()).isEqualTo("refresh-token");
    }

    @Test
    void shouldThrowWhenUserNotFound() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        var command = new LoginUseCase.LoginCommand("unknown@example.com", "password123");

        assertThatThrownBy(() -> loginUseCase.execute(command))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldThrowWhenPasswordDoesNotMatch() {
        User user = User.reconstitute(
                UUID.randomUUID(), "john@example.com", "$2a$12$hashed",
                "John", "Doe", true, Set.of(Role.USER),
                LocalDateTime.now(), LocalDateTime.now());

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));
        when(passwordHasher.matches("wrongpassword", "$2a$12$hashed")).thenReturn(false);

        var command = new LoginUseCase.LoginCommand("john@example.com", "wrongpassword");

        assertThatThrownBy(() -> loginUseCase.execute(command))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldThrowWhenUserIsDisabled() {
        User user = User.reconstitute(
                UUID.randomUUID(), "john@example.com", "$2a$12$hashed",
                "John", "Doe", false, Set.of(Role.USER),
                LocalDateTime.now(), LocalDateTime.now());

        when(userRepository.findByEmail("john@example.com")).thenReturn(Optional.of(user));

        var command = new LoginUseCase.LoginCommand("john@example.com", "password123");

        assertThatThrownBy(() -> loginUseCase.execute(command))
                .isInstanceOf(UserDisabledException.class);
    }
}
