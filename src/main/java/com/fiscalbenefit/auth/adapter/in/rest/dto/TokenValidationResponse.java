package com.fiscalbenefit.auth.adapter.in.rest.dto;

public record TokenValidationResponse(boolean valid, String email, String userId) {
}
