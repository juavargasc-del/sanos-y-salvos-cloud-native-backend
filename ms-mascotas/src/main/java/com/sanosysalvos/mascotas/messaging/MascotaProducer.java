package com.sanosysalvos.mascotas.messaging;

import com.sanosysalvos.mascotas.config.RabbitMQConfig;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class MascotaProducer {

    private static final Logger log = LoggerFactory.getLogger(MascotaProducer.class);
    private final RabbitTemplate rabbitTemplate;

    public void publicarMascotaRegistrada(Long mascotaId) {
        rabbitTemplate.convertAndSend(
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                mascotaId.toString());
        log.info("[RABBITMQ] Evento publicado: ID {}, exchange={}, routingKey={}",
                mascotaId, RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY);

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.TOPIC_EXCHANGE,
                RabbitMQConfig.ROUTING_KEY,
                mascotaId.toString());
        log.info("[RABBITMQ] Evento publicado: ID {}, exchange={}, routingKey={}",
                mascotaId, RabbitMQConfig.TOPIC_EXCHANGE, RabbitMQConfig.ROUTING_KEY);
    }
}