package com.fiscalbenefit.auth.application.usecase;

import com.fiscalbenefit.auth.domain.exception.UserAlreadyExistsException;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegisterUseCaseTest {

    @Mock private UserRepository userRepository;
    @Mock private RefreshTokenRepository refreshTokenRepository;
    @Mock private TokenBlacklistRepository tokenBlacklistRepository;
    @Mock private PasswordHasher passwordHasher;
    @Mock private TokenProvider tokenProvider;

    private RegisterUseCase registerUseCase;

    @BeforeEach
    void setUp() {
        AuthDomainService authDomainService = new AuthDomainService(
                userRepository, refreshTokenRepository, tokenBlacklistRepository,
                passwordHasher, tokenProvider);
        registerUseCase = new RegisterUseCase(authDomainService);
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        var command = new RegisterUseCase.RegisterCommand(
                "john@example.com", "password123", "John", "Doe");

        when(userRepository.existsByEmail("john@example.com")).thenReturn(false);
        when(passwordHasher.hash("password123")).thenReturn("$2a$12$hashedpassword");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        User user = registerUseCase.execute(command);

        assertThat(user).isNotNull();
        assertThat(user.getEmail()).isEqualTo("john@example.com");
        assertThat(user.getFirstName()).isEqualTo("John");
        assertThat(user.getLastName()).isEqualTo("Doe");
        assertThat(user.getPasswordHash()).isEqualTo("$2a$12$hashedpassword");
        assertThat(user.isEnabled()).isTrue();
        assertThat(user.getRoles()).contains(Role.USER);
        assertThat(user.getId()).isNotNull();

        verify(userRepository).existsByEmail("john@example.com");
        verify(passwordHasher).hash("password123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void shouldThrowWhenUserAlreadyExists() {
        var command = new RegisterUseCase.RegisterCommand(
                "existing@example.com", "password123", "Jane", "Doe");

        when(userRepository.existsByEmail("existing@example.com")).thenReturn(true);

        assertThatThrownBy(() -> registerUseCase.execute(command))
                .isInstanceOf(UserAlreadyExistsException.class)
                .hasMessageContaining("already exists");

        verify(userRepository, never()).save(any());
    }
}
