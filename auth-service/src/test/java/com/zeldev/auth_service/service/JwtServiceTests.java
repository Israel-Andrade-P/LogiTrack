package com.zeldev.auth_service.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JwtServiceTests {
    @Mock
    JwtEncoder jwtEncoder;

    @InjectMocks
    JwtService jwtService;

    @Test
    @DisplayName("Should encode an RS256 access token with the expected identity, audience, roles, and lifetime")
    void generateAccessTokenTest() {
        var encodedJwt = Jwt.withTokenValue("signed-access-token")
                .header("alg", "RS256")
                .claim("sub", "user-123")
                .build();
        when(jwtEncoder.encode(any(JwtEncoderParameters.class))).thenReturn(encodedJwt);

        var token = jwtService.generateAccessToken("user-123", List.of("ROLE_USER"));

        var parametersCaptor = ArgumentCaptor.forClass(JwtEncoderParameters.class);
        verify(jwtEncoder).encode(parametersCaptor.capture());

        var parameters = parametersCaptor.getValue();
        var claims = parameters.getClaims();
        assertThat(parameters.getJwsHeader().getAlgorithm()).isEqualTo(SignatureAlgorithm.RS256);
        assertThat(claims.getIssuer()).hasToString("http://auth.zeldev.com");
        assertThat(claims.getSubject()).isEqualTo("user-123");
        assertThat(claims.getAudience())
                .containsExactly("user-service", "order-service", "delivery-service", "tracking-service");
        assertThat(claims.getClaims().get("roles")).isEqualTo(List.of("ROLE_USER"));
        assertThat(claims.getIssuedAt()).isNotNull();
        assertThat(claims.getExpiresAt()).isAfter(claims.getIssuedAt());
        assertThat(Duration.between(claims.getIssuedAt(), claims.getExpiresAt())).isEqualTo(Duration.ofMinutes(15));
        assertThat(token).isEqualTo("signed-access-token");
    }
}
