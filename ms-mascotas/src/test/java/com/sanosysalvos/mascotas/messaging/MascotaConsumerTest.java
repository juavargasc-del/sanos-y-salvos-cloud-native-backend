package com.sanosysalvos.mascotas.messaging;

import com.rabbitmq.client.Channel;
import com.sanosysalvos.mascotas.config.RabbitMQConfig;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class MascotaConsumerTest {

    private final RabbitMessageProcessingSupport processingSupport =
            mock(RabbitMessageProcessingSupport.class);

    @Test
    void listener_debeUsarColaYDlqRegistradas() {
        Channel channel = mock(Channel.class);
        MascotaConsumer consumer = new MascotaConsumer(processingSupport);

        consumer.recibirMascotaRegistrada("15", channel, 42L);

        verify(processingSupport).process(
                eq("15"),
                eq(RabbitMQConfig.QUEUE),
                eq(RabbitMQConfig.DLQ),
                eq(RabbitDlqFailureSimulator.REGISTRADAS_FAILURE_PROPERTY),
                eq(channel),
                eq(42L),
                any(Runnable.class));
    }
}
