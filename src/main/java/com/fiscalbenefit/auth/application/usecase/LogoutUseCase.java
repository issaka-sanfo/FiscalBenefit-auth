package com.fiscalbenefit.auth.application.usecase;

import com.fiscalbenefit.auth.domain.service.AuthDomainService;

import java.time.LocalDateTime;

public class LogoutUseCase {

    private final AuthDomainService authDomainService;

    public LogoutUseCase(AuthDomainService authDomainService) {
        this.authDomainService = authDomainService;
    }

    public void execute(LogoutCommand command) {
        authDomainService.logout(command.accessTokenJti(), command.accessTokenExpiry(), command.refreshToken());
    }

    public record LogoutCommand(String accessTokenJti, LocalDateTime accessTokenExpiry, String refreshToken) {
    }
}
