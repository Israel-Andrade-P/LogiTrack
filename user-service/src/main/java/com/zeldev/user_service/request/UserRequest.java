package com.zeldev.user_service.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "New user registration details. Registration assigns the USER role.")
public record UserRequest(
        @NotBlank(message = "Email field is required")
        @NotNull(message = "Email field is required")
        @Email(message = "Invalid email")
        @Schema(description = "User's email address", example = "kate@example.com", requiredMode = Schema.RequiredMode.REQUIRED)
        String email,
        @NotBlank(message = "Password field is required")
        @NotNull(message = "Password field is required")
        @Size(min = 4, max = 30, message = "Password must be between 4 to 30 characters")
        @Schema(description = "Password (4 to 30 characters); stored as a BCrypt hash", example = "123456", requiredMode = Schema.RequiredMode.REQUIRED)
        String password
) {
}
