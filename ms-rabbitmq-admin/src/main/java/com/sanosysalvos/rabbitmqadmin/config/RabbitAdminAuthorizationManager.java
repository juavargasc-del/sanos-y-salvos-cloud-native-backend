package com.sanosysalvos.rabbitmqadmin.config;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;

public final class RabbitAdminAuthorizationManager
        implements AuthorizationManager<RequestAuthorizationContext> {

    private final String allowedTenantId;
    private final Set<String> allowedObjectIds;

    public RabbitAdminAuthorizationManager(
            String allowedTenantId, String allowedObjectIds) {
        this.allowedTenantId = normalize(allowedTenantId);
        this.allowedObjectIds = parseObjectIds(allowedObjectIds);
    }

    @Override
    public AuthorizationDecision check(
            Supplier<Authentication> authentication,
            RequestAuthorizationContext context) {
        Authentication current = authentication.get();
        if (!(current instanceof JwtAuthenticationToken jwtAuthentication)) {
            return new AuthorizationDecision(false);
        }

        String tenantId = normalize(
                jwtAuthentication.getToken().getClaimAsString("tid"));
        String objectId = normalize(
                jwtAuthentication.getToken().getClaimAsString("oid"));
        boolean authorized = !allowedTenantId.isEmpty()
                && !allowedObjectIds.isEmpty()
                && allowedTenantId.equals(tenantId)
                && allowedObjectIds.contains(objectId);
        return new AuthorizationDecision(authorized);
    }

    private static Set<String> parseObjectIds(String objectIds) {
        if (objectIds == null || objectIds.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(objectIds.split(","))
                .map(RabbitAdminAuthorizationManager::normalize)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
