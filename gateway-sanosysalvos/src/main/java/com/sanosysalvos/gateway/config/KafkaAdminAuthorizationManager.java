package com.sanosysalvos.gateway.config;

import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.authorization.ReactiveAuthorizationManager;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.web.server.authorization.AuthorizationContext;
import org.springframework.security.oauth2.jwt.Jwt;
import reactor.core.publisher.Mono;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

public final class KafkaAdminAuthorizationManager
        implements ReactiveAuthorizationManager<AuthorizationContext> {

    private final String allowedTenantId;
    private final Set<String> allowedObjectIds;

    public KafkaAdminAuthorizationManager(
            String allowedTenantId, String allowedObjectIds) {
        this.allowedTenantId = normalize(allowedTenantId);
        this.allowedObjectIds = parseObjectIds(allowedObjectIds);
    }

    @Override
    public Mono<AuthorizationDecision> check(
            Mono<Authentication> authentication,
            AuthorizationContext context) {
        return authentication
                .filter(JwtAuthenticationToken.class::isInstance)
                .cast(JwtAuthenticationToken.class)
                .map(jwtAuthentication -> new AuthorizationDecision(
                        isAuthorized(jwtAuthentication.getToken())))
                .defaultIfEmpty(new AuthorizationDecision(false));
    }

    private boolean isAuthorized(Jwt jwt) {
        String tenantId = normalize(jwt.getClaimAsString("tid"));
        String objectId = normalize(jwt.getClaimAsString("oid"));
        return !allowedTenantId.isEmpty()
                && !allowedObjectIds.isEmpty()
                && allowedTenantId.equals(tenantId)
                && allowedObjectIds.contains(objectId);
    }

    private static Set<String> parseObjectIds(String objectIds) {
        if (objectIds == null || objectIds.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(objectIds.split(","))
                .map(KafkaAdminAuthorizationManager::normalize)
                .filter(value -> !value.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
    }

    private static String normalize(String value) {
        return value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
    }
}
