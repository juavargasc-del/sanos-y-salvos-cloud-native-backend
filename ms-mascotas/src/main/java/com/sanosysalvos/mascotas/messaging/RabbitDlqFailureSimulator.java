package com.sanosysalvos.mascotas.messaging;

import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.stereotype.Component;

@Component
public class RabbitDlqFailureSimulator {

    public static final String TEST_MESSAGE_PREFIX_PROPERTY =
            "mascotas.rabbitmq.dlq-test.message-prefix";
    public static final String REGISTRADAS_FAILURE_PROPERTY =
            "mascotas.rabbitmq.simulate-processing-error";
    public static final String NOTIFICACIONES_FAILURE_PROPERTY =
            "mascotas.rabbitmq.notificaciones.simulate-processing-error";
    public static final String AUDITORIA_FAILURE_PROPERTY =
            "mascotas.rabbitmq.auditoria.simulate-processing-error";

    private static final String DEFAULT_TEST_MESSAGE_PREFIX = "DLQ-TEST-";

    private final Environment environment;

    public RabbitDlqFailureSimulator(Environment environment) {
        this.environment = environment;
    }

    public boolean shouldFail(String failureProperty, String messageId) {
        if (!environment.acceptsProfiles(Profiles.of("local-test"))
                || !environment.getProperty(failureProperty, Boolean.class, false)) {
            return false;
        }

        String prefix = environment.getProperty(
                TEST_MESSAGE_PREFIX_PROPERTY, DEFAULT_TEST_MESSAGE_PREFIX);
        if (prefix.isBlank()) {
            throw new IllegalStateException(
                    "El prefijo de mensajes de prueba DLQ no puede estar vacío");
        }
        return messageId != null && messageId.startsWith(prefix);
    }
}
