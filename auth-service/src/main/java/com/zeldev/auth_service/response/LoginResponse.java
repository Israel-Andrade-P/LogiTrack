package com.zeldev.auth_service.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Bearer access token returned after successful authentication")
public record LoginResponse(String accessToken, String tokenType) {
}
