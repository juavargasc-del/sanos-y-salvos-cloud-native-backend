package com.sanosysalvos.gateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.server.authorization.AuthorizationContext;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KafkaAdminAuthorizationManagerTest {

    private static final String TENANT_ID =
            "11111111-1111-1111-1111-111111111111";
    private static final String ADMIN_OBJECT_ID =
            "22222222-2222-2222-2222-222222222222";

    private final AuthorizationContext context = new AuthorizationContext(
            MockServerWebExchange.from(
                    MockServerHttpRequest.get("/api/kafka/admin/topics").build()));
    private final AuthorizationContext rabbitAdminContext = new AuthorizationContext(
            MockServerWebExchange.from(
                    MockServerHttpRequest.get("/api/admin/rabbitmq/queues").build()));

    @Test
    void permiteOidAutorizadoDentroDelTenantPermitido() {
        KafkaAdminAuthorizationManager manager =
                new KafkaAdminAuthorizationManager(
                        TENANT_ID, ADMIN_OBJECT_ID);

        assertTrue(check(manager, jwt(ADMIN_OBJECT_ID, TENANT_ID)).isGranted());
    }

    @Test
    void permiteOidAutorizadoEnLaRutaRabbitAdmin() {
        KafkaAdminAuthorizationManager manager =
                new KafkaAdminAuthorizationManager(
                        TENANT_ID, ADMIN_OBJECT_ID);

        assertTrue(check(manager, jwt(ADMIN_OBJECT_ID, TENANT_ID),
                rabbitAdminContext).isGranted());
    }

    @Test
    void deniegaOidNoIncluidoEnLaAllowlistEnLaRutaRabbitAdmin() {
        KafkaAdminAuthorizationManager manager =
                new KafkaAdminAuthorizationManager(
                        TENANT_ID, ADMIN_OBJECT_ID);

        assertFalse(check(manager, jwt(
                "33333333-3333-3333-3333-333333333333",
                TENANT_ID), rabbitAdminContext).isGranted());
    }

    @Test
    void deniegaOidNoIncluidoEnLaAllowlist() {
        KafkaAdminAuthorizationManager manager =
                new KafkaAdminAuthorizationManager(
                        TENANT_ID, ADMIN_OBJECT_ID);

        assertFalse(check(manager, jwt(
                "33333333-3333-3333-3333-333333333333",
                TENANT_ID)).isGranted());
    }

    @Test
    void deniegaUsuarioDeOtroTenant() {
        KafkaAdminAuthorizationManager manager =
                new KafkaAdminAuthorizationManager(
                        TENANT_ID, ADMIN_OBJECT_ID);

        assertFalse(check(manager, jwt(
                ADMIN_OBJECT_ID,
                "44444444-4444-4444-4444-444444444444")).isGranted());
    }

    @Test
    void deniegaSiLaAllowlistNoEstaConfigurada() {
        KafkaAdminAuthorizationManager manager =
                new KafkaAdminAuthorizationManager(TENANT_ID, "");

        assertFalse(check(manager, jwt(ADMIN_OBJECT_ID, TENANT_ID)).isGranted());
    }

    @Test
    void deniegaSiFaltaOidOTidEnElToken() {
        KafkaAdminAuthorizationManager manager =
                new KafkaAdminAuthorizationManager(
                        TENANT_ID, ADMIN_OBJECT_ID);
        Jwt missingObjectId = jwt(null, TENANT_ID);
        Jwt missingTenantId = jwt(ADMIN_OBJECT_ID, null);

        assertFalse(check(manager, missingObjectId).isGranted());
        assertFalse(check(manager, missingTenantId).isGranted());
    }

    private AuthorizationDecision check(
            KafkaAdminAuthorizationManager manager, Jwt jwt) {
        return check(manager, jwt, context);
    }

    private AuthorizationDecision check(
            KafkaAdminAuthorizationManager manager,
            Jwt jwt,
            AuthorizationContext authorizationContext) {
        return manager.check(
                Mono.just(new JwtAuthenticationToken(jwt)), authorizationContext).block();
    }

    private Jwt jwt(String objectId, String tenantId) {
        Jwt.Builder builder = Jwt.withTokenValue("test-token")
                .header("alg", "none");
        if (objectId != null) {
            builder.claim("oid", objectId);
        }
        if (tenantId != null) {
            builder.claim("tid", tenantId);
        }
        return builder.build();
    }
}
