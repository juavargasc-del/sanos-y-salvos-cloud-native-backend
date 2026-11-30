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
public class MascotaAuditoriaConsumer {

    private static final Logger log =
            LoggerFactory.getLogger(MascotaAuditoriaConsumer.class);
    private final RabbitMessageProcessingSupport processingSupport;

    public MascotaAuditoriaConsumer(RabbitMessageProcessingSupport processingSupport) {
        this.processingSupport = processingSupport;
    }

    @RabbitListener(queues = RabbitMQConfig.AUDITORIA_QUEUE)
    public void registrarEventoAuditoria(
            String mascotaId,
            Channel channel,
            @Header(AmqpHeaders.DELIVERY_TAG) long deliveryTag) {
        processingSupport.process(
                mascotaId,
                RabbitMQConfig.AUDITORIA_QUEUE,
                RabbitMQConfig.AUDITORIA_DLQ,
                RabbitDlqFailureSimulator.AUDITORIA_FAILURE_PROPERTY,
                channel,
                deliveryTag,
                () -> log.info(
                        "[RABBITMQ] Evento de auditoría registrado en log para ID {}; "
                                + "sin persistencia externa",
                        mascotaId));
    }
}
