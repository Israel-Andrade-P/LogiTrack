package com.zeldev.user_service.response;

public record UserCredentialsResponse(
        String userId,
        String passwordHash,
        String role
) {
}
