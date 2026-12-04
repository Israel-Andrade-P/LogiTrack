package com.zeldev.user_service.controller;

import com.zeldev.user_service.request.UserRequest;
import com.zeldev.user_service.response.UserCredentialsResponse;
import com.zeldev.user_service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.validation.annotation.Validated;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static org.springframework.http.HttpStatus.CREATED;

@RestController
@RequiredArgsConstructor
@Validated
@Tag(name = "Users", description = "Account registration and internal credential lookup")
public class UserController {
    private final UserService userService;

    @PostMapping("/users/register")
    @Operation(summary = "Register a user", description = "Creates a user with the default USER role and stores a BCrypt password hash.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "User registered"),
            @ApiResponse(responseCode = "400", description = "Request validation failed")
    })
    public ResponseEntity<String> register(@RequestBody @Valid UserRequest request) {
        userService.register(request);
        return ResponseEntity.status(CREATED).body("User registered");
    }

    @GetMapping("/internal/users/credentials")
    @Operation(
            summary = "Look up login credentials by email",
            description = "Internal endpoint for Auth Service. Returns the user ID, password hash, and role; do not expose this endpoint to public clients.",
            security = @SecurityRequirement(name = "internalBasicAuth")
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Credentials found"),
            @ApiResponse(responseCode = "401", description = "Missing or invalid internal Basic credentials"),
            @ApiResponse(responseCode = "404", description = "No user has this email"),
            @ApiResponse(responseCode = "400", description = "Email is blank or invalid")
    })
    public ResponseEntity<UserCredentialsResponse> credentials(
            @Parameter(name = "email", description = "Email address to look up", in = ParameterIn.QUERY, required = true, example = "user@example.com")
            @RequestParam @NotBlank @Email String email
    ) {
        return userService.findCredentialsByEmail(email)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
