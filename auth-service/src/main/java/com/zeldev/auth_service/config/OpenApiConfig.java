package com.zeldev.auth_service.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "LogiTrack Auth Service API",
        version = "1.0.0",
        description = "Authenticate users and expose the public JWK used to verify LogiTrack access tokens."
))
public class OpenApiConfig {
}
