package com.fiscalbenefit.auth.application.usecase;

import com.fiscalbenefit.auth.domain.model.AuthTokens;
import com.fiscalbenefit.auth.domain.service.AuthDomainService;

public class RefreshTokenUseCase {

    private final AuthDomainService authDomainService;

    public RefreshTokenUseCase(AuthDomainService authDomainService) {
        this.authDomainService = authDomainService;
    }

    public AuthTokens execute(String refreshToken) {
        return authDomainService.refreshAccessToken(refreshToken);
    }
}
