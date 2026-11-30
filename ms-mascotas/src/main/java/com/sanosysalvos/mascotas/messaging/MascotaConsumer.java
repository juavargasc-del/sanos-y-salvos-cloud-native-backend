package com.sanosysalvos.mascotas.messaging;

import com.rabbitmq.client.Channel;
import com.sanosysalvos.mascotas.config.RabbitMQConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.support.AmqpHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class MascotaConsumer {

    private static final Logger log = LoggerFactory.getLogger(MascotaConsumer.class);
    private final RabbitMessageProcessingSupport processingSupport;

    public MascotaConsumer(RabbitMessageProcessingSupport processingSupport) {
        this.processingSupport = processingSupport;
    }

    @RabbitListener(queues = RabbitMQConfig.QUEUE)
    public void recibirMascotaRegistrada(
            String mascotaId,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        processingSupport.process(
                mascotaId,
                RabbitMQConfig.QUEUE,
                RabbitMQConfig.DLQ,
                RabbitDlqFailureSimulator.REGISTRADAS_FAILURE_PROPERTY,
                channel,
                deliveryTag,
                () -> log.info(
                        "[RABBITMQ] Procesamiento de notificación completado para ID {}",
                        mascotaId));
    }
}
