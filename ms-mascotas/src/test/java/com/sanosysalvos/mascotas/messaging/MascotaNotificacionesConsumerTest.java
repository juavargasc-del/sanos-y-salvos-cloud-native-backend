package com.sanosysalvos.mascotas.messaging;

import com.rabbitmq.client.Channel;
import com.sanosysalvos.mascotas.config.RabbitMQConfig;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MascotaNotificacionesConsumerTest {

    @Test
    void listener_debeUsarColaYDlqDeNotificaciones() {
        RabbitMessageProcessingSupport support =
                mock(RabbitMessageProcessingSupport.class);
        Channel channel = mock(Channel.class);
        MascotaNotificacionesConsumer consumer =
                new MascotaNotificacionesConsumer(support);

        consumer.recibirEventoMascota("42", channel, 7L);

        verify(support).process(
                eq("42"),
                eq(RabbitMQConfig.NOTIFICACIONES_QUEUE),
                eq(RabbitMQConfig.NOTIFICACIONES_DLQ),
                eq(RabbitDlqFailureSimulator.NOTIFICACIONES_FAILURE_PROPERTY),
                eq(channel),
                eq(7L),
                any(Runnable.class));
    }
}
