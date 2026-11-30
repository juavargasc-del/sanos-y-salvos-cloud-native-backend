package com.sanosysalvos.rabbitmqadmin.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RabbitAdminAuthorizationManagerTest {

    private static final String TENANT_ID =
            "11111111-1111-1111-1111-111111111111";
    private static final String ADMIN_OBJECT_ID =
            "22222222-2222-2222-2222-222222222222";

    private final RequestAuthorizationContext context =
            new RequestAuthorizationContext(
                    new MockHttpServletRequest("GET", "/api/admin/rabbitmq/queues"));

    @Test
    void permiteObjectIdIncluidoEnLaAllowlistDelTenant() {
        RabbitAdminAuthorizationManager manager =
                new RabbitAdminAuthorizationManager(TENANT_ID, ADMIN_OBJECT_ID);

        assertTrue(check(manager, jwt(ADMIN_OBJECT_ID, TENANT_ID)).isGranted());
    }

    @Test
    void deniegaObjectIdNoIncluidoEnLaAllowlist() {
        RabbitAdminAuthorizationManager manager =
                new RabbitAdminAuthorizationManager(TENANT_ID, ADMIN_OBJECT_ID);

        assertFalse(check(manager, jwt(
                "33333333-3333-3333-3333-333333333333",
                TENANT_ID)).isGranted());
    }

    @Test
    void deniegaTenantIncorrecto() {
        RabbitAdminAuthorizationManager manager =
                new RabbitAdminAuthorizationManager(TENANT_ID, ADMIN_OBJECT_ID);

        assertFalse(check(manager, jwt(
                ADMIN_OBJECT_ID,
                "44444444-4444-4444-4444-444444444444")).isGranted());
    }

    @Test
    void deniegaClaimsTidYOidAusentes() {
        RabbitAdminAuthorizationManager manager =
                new RabbitAdminAuthorizationManager(TENANT_ID, ADMIN_OBJECT_ID);

        assertFalse(check(manager, jwt(null, TENANT_ID)).isGranted());
        assertFalse(check(manager, jwt(ADMIN_OBJECT_ID, null)).isGranted());
    }

    @Test
    void deniegaCuandoLaAllowlistEstaVacia() {
        RabbitAdminAuthorizationManager manager =
                new RabbitAdminAuthorizationManager(TENANT_ID, "");

        assertFalse(check(manager, jwt(ADMIN_OBJECT_ID, TENANT_ID)).isGranted());
    }

    @Test
    void deniegaAutenticacionQueNoEsJwt() {
        RabbitAdminAuthorizationManager manager =
                new RabbitAdminAuthorizationManager(TENANT_ID, ADMIN_OBJECT_ID);

        assertFalse(check(manager, null).isGranted());
    }

    private AuthorizationDecision check(
            RabbitAdminAuthorizationManager manager, Jwt jwt) {
        Authentication authentication = jwt == null
                ? null
                : new JwtAuthenticationToken(jwt);
        Supplier<Authentication> authenticationSupplier = () -> authentication;
        return manager.check(authenticationSupplier, context);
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
