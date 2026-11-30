package com.sanosysalvos.mascotas.messaging;

import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class RabbitMessageProcessingSupportTest {

    private static final long DELIVERY_TAG = 42L;
    private static final String SOURCE_QUEUE = "mascotas.notificaciones.queue";
    private static final String DLQ = "mascotas.notificaciones.dlq";
    private static final String FAILURE_PROPERTY =
            RabbitDlqFailureSimulator.NOTIFICACIONES_FAILURE_PROPERTY;

    @Test
    void process_debeEnviarAckDespuesDeProcesarCorrectamente() throws Exception {
        Channel channel = mock(Channel.class);
        Runnable processor = mock(Runnable.class);
        RabbitMessageProcessingSupport support = support(false);

        support.process("42", SOURCE_QUEUE, DLQ, FAILURE_PROPERTY,
                channel, DELIVERY_TAG, processor);

        verify(processor).run();
        verify(channel).basicAck(DELIVERY_TAG, false);
        verify(channel, never()).basicNack(DELIVERY_TAG, false, false);
    }

    @Test
    void process_debeReintentarTresVecesYEnviarNackSinRequeue()
            throws Exception {
        Channel channel = mock(Channel.class);
        Runnable processor = mock(Runnable.class);
        MockEnvironment environment = localTestEnvironment(true);
        RabbitDlqFailureSimulator simulator =
                spy(new RabbitDlqFailureSimulator(environment));
        RabbitMessageProcessingSupport support =
                new RabbitMessageProcessingSupport(simulator);
        String messageId = "DLQ-TEST-notificaciones-42";

        support.process(messageId, SOURCE_QUEUE, DLQ, FAILURE_PROPERTY,
                channel, DELIVERY_TAG, processor);

        verify(simulator, times(3)).shouldFail(FAILURE_PROPERTY, messageId);
        verify(processor, never()).run();
        verify(channel).basicNack(DELIVERY_TAG, false, false);
        verify(channel, never()).basicAck(DELIVERY_TAG, false);
    }

    @Test
    void process_noDebeFallarMensajesNormalesAunqueLaSimulacionEsteActiva()
            throws Exception {
        Channel channel = mock(Channel.class);
        Runnable processor = mock(Runnable.class);
        RabbitMessageProcessingSupport support = support(true);

        support.process("42", SOURCE_QUEUE, DLQ, FAILURE_PROPERTY,
                channel, DELIVERY_TAG, processor);

        verify(processor).run();
        verify(channel).basicAck(DELIVERY_TAG, false);
        verify(channel, never()).basicNack(DELIVERY_TAG, false, false);
    }

    private RabbitMessageProcessingSupport support(boolean simulateFailure) {
        return new RabbitMessageProcessingSupport(
                new RabbitDlqFailureSimulator(
                        localTestEnvironment(simulateFailure)));
    }

    private MockEnvironment localTestEnvironment(boolean simulateFailure) {
        MockEnvironment environment = new MockEnvironment();
        environment.setActiveProfiles("local-test");
        environment.setProperty(FAILURE_PROPERTY, Boolean.toString(simulateFailure));
        environment.setProperty(
                RabbitDlqFailureSimulator.TEST_MESSAGE_PREFIX_PROPERTY, "DLQ-TEST-");
        return environment;
    }
}
