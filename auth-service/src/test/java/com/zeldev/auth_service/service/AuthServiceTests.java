package com.zeldev.auth_service.service;

import com.zeldev.auth_service.request.LoginRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTests {
    @Mock
    AuthenticationManager authenticationManager;

    @Mock
    JwtService jwtService;

    @InjectMocks
    AuthService authService;

    @Test
    @DisplayName("Should authenticate with email and issue a bearer token for the user ID and roles")
    void loginTest() {
        var request = new LoginRequest("kate@example.com", "123456");
        var principal = User.withUsername("user-123")
                .password("encoded-password")
                .authorities(new SimpleGrantedAuthority("ROLE_USER"))
                .build();
        Authentication authenticated = new UsernamePasswordAuthenticationToken(
                principal,
                null,
                principal.getAuthorities()
        );

        when(authenticationManager.authenticate(any(Authentication.class))).thenReturn(authenticated);
        when(jwtService.generateAccessToken("user-123", List.of("ROLE_USER")))
                .thenReturn("signed-access-token");

        var response = authService.login(request);

        var authenticationCaptor = ArgumentCaptor.forClass(Authentication.class);
        verify(authenticationManager).authenticate(authenticationCaptor.capture());
        var authenticationRequest = (UsernamePasswordAuthenticationToken) authenticationCaptor.getValue();
        assertThat(authenticationRequest.getPrincipal()).isEqualTo("kate@example.com");
        assertThat(authenticationRequest.getCredentials()).isEqualTo("123456");
        assertThat(authenticationRequest.isAuthenticated()).isFalse();

        verify(jwtService).generateAccessToken("user-123", List.of("ROLE_USER"));
        assertThat(response.accessToken()).isEqualTo("signed-access-token");
        assertThat(response.tokenType()).isEqualTo("Bearer");
    }

    @Test
    @DisplayName("Should not issue a token when authentication fails")
    void loginWithInvalidCredentialsTest() {
        var request = new LoginRequest("kate@example.com", "wrong-password");
        when(authenticationManager.authenticate(any(Authentication.class)))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Bad credentials");

        verifyNoInteractions(jwtService);
    }
}
