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
public class MascotaNotificacionesConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(MascotaNotificacionesConsumer.class);
    private final RabbitMessageProcessingSupport processingSupport;

    public MascotaNotificacionesConsumer(
            RabbitMessageProcessingSupport processingSupport) {
        this.processingSupport = processingSupport;
    }

    @RabbitListener(queues = RabbitMQConfig.NOTIFICACIONES_QUEUE)
    public void recibirEventoMascota(
            String mascotaId,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        processingSupport.process(
                mascotaId,
                RabbitMQConfig.NOTIFICACIONES_QUEUE,
                RabbitMQConfig.NOTIFICACIONES_DLQ,
                RabbitDlqFailureSimulator.NOTIFICACIONES_FAILURE_PROPERTY,
                channel,
                deliveryTag,
                () -> log.info(
                        "[RABBITMQ] Preparación de notificación simulada para ID {}; "
                                + "no se envía a un servicio externo",
                        mascotaId));
    }
}
