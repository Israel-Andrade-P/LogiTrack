package com.zeldev.auth_service.controller;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.jwk.JWKMatcher;
import com.nimbusds.jose.jwk.JWKSelector;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.proc.SecurityContext;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;

@RestController
@RequestMapping("/jwk")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Signing keys", description = "Public JWT verification keys")
public class JwksController {
    private final JWKSource<SecurityContext> jwkSource;

    @GetMapping(value = "/keys",
                produces = APPLICATION_JSON_VALUE)
    @Operation(summary = "Get the public JWK set", description = "Returns the public RSA signing key set used by resource services to verify Auth Service JWTs. Private key material is never returned.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Public JWK set returned")
    })
    public Map<String, Object> jwks() throws JOSEException {
        log.info("Sending public key to a service...");
        var keys = jwkSource.get(new JWKSelector(new JWKMatcher.Builder().build()), null);
        return new JWKSet(keys).toPublicJWKSet().toJSONObject();
    }
}
