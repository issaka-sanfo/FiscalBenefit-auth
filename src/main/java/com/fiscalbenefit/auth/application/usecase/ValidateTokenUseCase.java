package com.fiscalbenefit.auth.application.usecase;

import com.fiscalbenefit.auth.domain.port.TokenProvider;
import com.fiscalbenefit.auth.domain.service.AuthDomainService;

public class ValidateTokenUseCase {

    private final TokenProvider tokenProvider;
    private final AuthDomainService authDomainService;

    public ValidateTokenUseCase(TokenProvider tokenProvider, AuthDomainService authDomainService) {
        this.tokenProvider = tokenProvider;
        this.authDomainService = authDomainService;
    }

    public TokenValidationResult execute(String token) {
        if (!tokenProvider.validateToken(token)) {
            return new TokenValidationResult(false, null, null);
        }

        String jti = tokenProvider.extractJti(token);
        if (authDomainService.isTokenBlacklisted(jti)) {
            return new TokenValidationResult(false, null, null);
        }

        String email = tokenProvider.extractEmail(token);
        var userId = tokenProvider.extractUserId(token);
        return new TokenValidationResult(true, email, userId.toString());
    }

    public record TokenValidationResult(boolean valid, String email, String userId) {
    }
}
