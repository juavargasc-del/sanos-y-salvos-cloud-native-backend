package com.sanosysalvos.gateway.config;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class GatewayAdminRouteConfigurationTest {

    @Test
    void rabbitAdminRouteUsesInternalUrlAndPreservesThePath() throws IOException {
        Properties properties = new Properties();
        try (InputStream input =
                     getClass().getResourceAsStream("/application.properties")) {
            properties.load(input);
        }

        assertEquals("rabbitmq-admin-route",
                properties.getProperty("spring.cloud.gateway.routes[5].id"));
        assertEquals("${MS_RABBITMQ_ADMIN_URL:http://ms-rabbitmq-admin:8090}",
                properties.getProperty("spring.cloud.gateway.routes[5].uri"));
        assertEquals("Path=/api/admin/rabbitmq,/api/admin/rabbitmq/**",
                properties.getProperty(
                        "spring.cloud.gateway.routes[5].predicates[0]"));
        assertNull(properties.getProperty(
                "spring.cloud.gateway.routes[5].filters[0]"));
    }
}
