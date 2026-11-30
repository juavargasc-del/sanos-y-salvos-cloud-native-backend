package com.sanosysalvos.rabbitmqadmin.config;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RabbitAdminJwtValidatorTest {

    private static final String ISSUER = "https://issuer.example/";
    private static final String AUDIENCE = "api://sanosysalvos";

    private final OAuth2TokenValidator<Jwt> validator =
            new SecurityConfig().entraJwtValidator(ISSUER, AUDIENCE);

    @Test
    void aceptaIssuerAudienceYVigenciaCorrectos() {
        assertValid(validator.validate(jwt(
                ISSUER, List.of(AUDIENCE), Instant.now().plusSeconds(60))));
    }

    @Test
    void rechazaIssuerIncorrecto() {
        assertInvalid(validator.validate(jwt(
                "https://issuer-incorrecto.example/",
                List.of(AUDIENCE),
                Instant.now().plusSeconds(60))));
    }

    @Test
    void rechazaAudienceIncorrecta() {
        assertInvalid(validator.validate(jwt(
                ISSUER,
                List.of("api://otra-audience"),
                Instant.now().plusSeconds(60))));
    }

    @Test
    void rechazaTokenExpirado() {
        assertInvalid(validator.validate(jwt(
                ISSUER,
                List.of(AUDIENCE),
                Instant.now().minusSeconds(300))));
    }

    private Jwt jwt(String issuer, List<String> audiences, Instant expiresAt) {
        Instant now = Instant.now();
        Instant issuedAt = expiresAt.isBefore(now)
                ? expiresAt.minusSeconds(60)
                : now.minusSeconds(60);
        return Jwt.withTokenValue("test-token")
                .header("alg", "none")
                .issuer(issuer)
                .audience(audiences)
                .issuedAt(issuedAt)
                .expiresAt(expiresAt)
                .build();
    }

    private void assertValid(OAuth2TokenValidatorResult result) {
        assertFalse(result.hasErrors());
    }

    private void assertInvalid(OAuth2TokenValidatorResult result) {
        assertTrue(result.hasErrors());
    }
}
