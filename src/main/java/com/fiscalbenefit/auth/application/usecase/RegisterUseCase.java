package com.fiscalbenefit.auth.application.usecase;

import com.fiscalbenefit.auth.domain.model.User;
import com.fiscalbenefit.auth.domain.service.AuthDomainService;

public class RegisterUseCase {

    private final AuthDomainService authDomainService;

    public RegisterUseCase(AuthDomainService authDomainService) {
        this.authDomainService = authDomainService;
    }

    public User execute(RegisterCommand command) {
        return authDomainService.registerUser(
                command.email(),
                command.password(),
                command.firstName(),
                command.lastName()
        );
    }

    public record RegisterCommand(String email, String password, String firstName, String lastName) {
    }
}
