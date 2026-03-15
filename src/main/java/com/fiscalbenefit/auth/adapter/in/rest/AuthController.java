package com.fiscalbenefit.auth.adapter.in.rest;

import com.fiscalbenefit.auth.adapter.in.rest.dto.AuthResponse;
import com.fiscalbenefit.auth.adapter.in.rest.dto.LoginRequest;
import com.fiscalbenefit.auth.adapter.in.rest.dto.LogoutRequest;
import com.fiscalbenefit.auth.adapter.in.rest.dto.RefreshRequest;
import com.fiscalbenefit.auth.adapter.in.rest.dto.RegisterRequest;
import com.fiscalbenefit.auth.adapter.in.rest.dto.TokenValidationResponse;
import com.fiscalbenefit.auth.adapter.in.rest.dto.UserResponse;
import com.fiscalbenefit.auth.application.usecase.LoginUseCase;
import com.fiscalbenefit.auth.application.usecase.LogoutUseCase;
import com.fiscalbenefit.auth.application.usecase.RefreshTokenUseCase;
import com.fiscalbenefit.auth.application.usecase.RegisterUseCase;
import com.fiscalbenefit.auth.application.usecase.ValidateTokenUseCase;
import com.fiscalbenefit.auth.domain.model.AuthTokens;
import com.fiscalbenefit.auth.domain.model.User;
import com.fiscalbenefit.auth.domain.port.TokenProvider;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final RegisterUseCase registerUseCase;
    private final LoginUseCase loginUseCase;
    private final RefreshTokenUseCase refreshTokenUseCase;
    private final LogoutUseCase logoutUseCase;
    private final ValidateTokenUseCase validateTokenUseCase;
    private final TokenProvider tokenProvider;

    public AuthController(RegisterUseCase registerUseCase,
                          LoginUseCase loginUseCase,
                          RefreshTokenUseCase refreshTokenUseCase,
                          LogoutUseCase logoutUseCase,
                          ValidateTokenUseCase validateTokenUseCase,
                          TokenProvider tokenProvider) {
        this.registerUseCase = registerUseCase;
        this.loginUseCase = loginUseCase;
        this.refreshTokenUseCase = refreshTokenUseCase;
        this.logoutUseCase = logoutUseCase;
        this.validateTokenUseCase = validateTokenUseCase;
        this.tokenProvider = tokenProvider;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        var command = new RegisterUseCase.RegisterCommand(
                request.email(), request.password(), request.firstName(), request.lastName());
        User user = registerUseCase.execute(command);
        UserResponse response = new UserResponse(
                user.getId().toString(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.getRoles().stream().map(Enum::name).collect(Collectors.toSet())
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        var command = new LoginUseCase.LoginCommand(request.email(), request.password());
        AuthTokens tokens = loginUseCase.execute(command);
        return ResponseEntity.ok(new AuthResponse(tokens.accessToken(), tokens.refreshToken()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(@Valid @RequestBody RefreshRequest request) {
        AuthTokens tokens = refreshTokenUseCase.execute(request.refreshToken());
        return ResponseEntity.ok(new AuthResponse(tokens.accessToken(), tokens.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader("Authorization") String authHeader,
                                       @Valid @RequestBody LogoutRequest request) {
        String accessToken = authHeader.substring(7);
        String jti = tokenProvider.extractJti(accessToken);
        long expirationMs = tokenProvider.getAccessTokenExpirationMs();
        LocalDateTime expiry = LocalDateTime.now().plusNanos(expirationMs * 1_000_000);

        logoutUseCase.execute(new LogoutUseCase.LogoutCommand(jti, expiry, request.refreshToken()));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/validate")
    public ResponseEntity<TokenValidationResponse> validate(
            @RequestHeader("Authorization") String authHeader) {
        String token = authHeader.substring(7);
        var result = validateTokenUseCase.execute(token);
        return ResponseEntity.ok(new TokenValidationResponse(result.valid(), result.email(), result.userId()));
    }
}
