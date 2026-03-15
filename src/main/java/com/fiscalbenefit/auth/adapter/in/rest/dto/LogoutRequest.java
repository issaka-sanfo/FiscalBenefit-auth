package com.fiscalbenefit.auth.adapter.in.rest.dto;

import jakarta.validation.constraints.NotBlank;

public record LogoutRequest(@NotBlank String refreshToken) {
}
