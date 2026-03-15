package com.fiscalbenefit.auth.infrastructure.config;

import com.fiscalbenefit.auth.application.usecase.LoginUseCase;
import com.fiscalbenefit.auth.application.usecase.LogoutUseCase;
import com.fiscalbenefit.auth.application.usecase.RefreshTokenUseCase;
import com.fiscalbenefit.auth.application.usecase.RegisterUseCase;
import com.fiscalbenefit.auth.application.usecase.ValidateTokenUseCase;
import com.fiscalbenefit.auth.domain.port.PasswordHasher;
import com.fiscalbenefit.auth.domain.port.RefreshTokenRepository;
import com.fiscalbenefit.auth.domain.port.TokenBlacklistRepository;
import com.fiscalbenefit.auth.domain.port.TokenProvider;
import com.fiscalbenefit.auth.domain.port.UserRepository;
import com.fiscalbenefit.auth.domain.service.AuthDomainService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public AuthDomainService authDomainService(
            UserRepository userRepository,
            RefreshTokenRepository refreshTokenRepository,
            TokenBlacklistRepository tokenBlacklistRepository,
            PasswordHasher passwordHasher,
            TokenProvider tokenProvider) {
        return new AuthDomainService(userRepository, refreshTokenRepository,
                tokenBlacklistRepository, passwordHasher, tokenProvider);
    }

    @Bean
    public RegisterUseCase registerUseCase(AuthDomainService authDomainService) {
        return new RegisterUseCase(authDomainService);
    }

    @Bean
    public LoginUseCase loginUseCase(AuthDomainService authDomainService) {
        return new LoginUseCase(authDomainService);
    }

    @Bean
    public RefreshTokenUseCase refreshTokenUseCase(AuthDomainService authDomainService) {
        return new RefreshTokenUseCase(authDomainService);
    }

    @Bean
    public LogoutUseCase logoutUseCase(AuthDomainService authDomainService) {
        return new LogoutUseCase(authDomainService);
    }

    @Bean
    public ValidateTokenUseCase validateTokenUseCase(TokenProvider tokenProvider,
                                                      AuthDomainService authDomainService) {
        return new ValidateTokenUseCase(tokenProvider, authDomainService);
    }
}
