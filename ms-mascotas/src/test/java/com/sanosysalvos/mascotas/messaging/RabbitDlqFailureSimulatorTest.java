package com.sanosysalvos.mascotas.messaging;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RabbitDlqFailureSimulatorTest {

    @Test
    void shouldFail_debeSerLocalIdentificableEIndependientePorConsumidor() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("local-test");
        environment.setProperty(
                RabbitDlqFailureSimulator.NOTIFICACIONES_FAILURE_PROPERTY, "true");
        RabbitDlqFailureSimulator simulator =
                new RabbitDlqFailureSimulator(environment);

        assertTrue(simulator.shouldFail(
                RabbitDlqFailureSimulator.NOTIFICACIONES_FAILURE_PROPERTY,
                "DLQ-TEST-notificaciones-42"));
        assertFalse(simulator.shouldFail(
                RabbitDlqFailureSimulator.AUDITORIA_FAILURE_PROPERTY,
                "DLQ-TEST-notificaciones-42"));
        assertFalse(simulator.shouldFail(
                RabbitDlqFailureSimulator.NOTIFICACIONES_FAILURE_PROPERTY, "42"));
    }

    @Test
    void shouldFail_debeIgnorarLaSimulacionFueraDelPerfilLocalTest() {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("test");
        environment.setProperty(
                RabbitDlqFailureSimulator.NOTIFICACIONES_FAILURE_PROPERTY, "true");
        RabbitDlqFailureSimulator simulator =
                new RabbitDlqFailureSimulator(environment);

        assertFalse(simulator.shouldFail(
                RabbitDlqFailureSimulator.NOTIFICACIONES_FAILURE_PROPERTY,
                "DLQ-TEST-notificaciones-42"));
    }
}
