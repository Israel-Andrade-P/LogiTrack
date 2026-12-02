package com.zeldev.auth_service.service;

import com.zeldev.auth_service.request.LoginRequest;
import com.zeldev.auth_service.response.LoginResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {
    private final AuthenticationManager manager;
    private final JwtService jwtService;

    public LoginResponse login(LoginRequest request) {
        var authRequest = UsernamePasswordAuthenticationToken.unauthenticated(request.email(), request.password());
        var authenticated = manager.authenticate(authRequest);
        var principal = (UserDetails) authenticated.getPrincipal();
        var roles = principal.getAuthorities().stream().map(GrantedAuthority::getAuthority).toList();
        var userId = principal.getUsername();

        var token = jwtService.generateAccessToken(userId, roles);

        log.info("Token created for user: {}", userId);
        return new LoginResponse(token, "Bearer");
    }
}
