package com.fiscalbenefit.auth.application.usecase;

import com.fiscalbenefit.auth.domain.model.AuthTokens;
import com.fiscalbenefit.auth.domain.service.AuthDomainService;

public class LoginUseCase {

    private final AuthDomainService authDomainService;

    public LoginUseCase(AuthDomainService authDomainService) {
        this.authDomainService = authDomainService;
    }

    public AuthTokens execute(LoginCommand command) {
        return authDomainService.authenticate(command.email(), command.password());
    }

    public record LoginCommand(String email, String password) {
    }
}
