package com.zeldev.auth_service.response;

public record UserCredentialsResponse(
        String userId,
        String passwordHash,
        String role
) {
}
