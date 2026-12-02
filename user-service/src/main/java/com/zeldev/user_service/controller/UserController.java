package com.zeldev.user_service.controller;

import com.zeldev.user_service.request.UserRequest;
import com.zeldev.user_service.response.UserCredentialsResponse;
import com.zeldev.user_service.service.UserService;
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
public class UserController {
    private final UserService userService;

    @PostMapping("/users/register")
    public ResponseEntity<String> register(@RequestBody @Valid UserRequest request) {
        userService.register(request);
        return ResponseEntity.status(CREATED).body("User registered");
    }

    @GetMapping("/internal/users/credentials")
    public ResponseEntity<UserCredentialsResponse> credentials(
            @RequestParam @NotBlank @Email String email
    ) {
        return userService.findCredentialsByEmail(email)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
