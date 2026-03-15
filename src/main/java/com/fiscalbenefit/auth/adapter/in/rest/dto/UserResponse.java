package com.fiscalbenefit.auth.adapter.in.rest.dto;

import java.util.Set;

public record UserResponse(String id, String email, String firstName, String lastName, Set<String> roles) {
}
