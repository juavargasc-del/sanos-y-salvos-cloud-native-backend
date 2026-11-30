package com.sanosysalvos.mascotas.messaging;

import com.rabbitmq.client.Channel;
import com.sanosysalvos.mascotas.config.RabbitMQConfig;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MascotaAuditoriaConsumerTest {

    @Test
    void listener_debeUsarColaYDlqDeAuditoria() {
        RabbitMessageProcessingSupport support =
                mock(RabbitMessageProcessingSupport.class);
        Channel channel = mock(Channel.class);
        MascotaAuditoriaConsumer consumer = new MascotaAuditoriaConsumer(support);

        consumer.registrarEventoAuditoria("42", channel, 8L);

        verify(support).process(
                eq("42"),
                eq(RabbitMQConfig.AUDITORIA_QUEUE),
                eq(RabbitMQConfig.AUDITORIA_DLQ),
                eq(RabbitDlqFailureSimulator.AUDITORIA_FAILURE_PROPERTY),
                eq(channel),
                eq(8L),
                any(Runnable.class));
    }
}
