package com.sanosysalvos.mascotas.messaging;

import com.sanosysalvos.mascotas.config.RabbitMQConfig;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;

class MascotaProducerTest {

    @Test
    void publicarMascotaRegistrada_debePublicarEnDirectYTopicConElMismoId() {
        RabbitTemplate rabbitTemplate = mock(RabbitTemplate.class);
        MascotaProducer producer = new MascotaProducer(rabbitTemplate);
        var inOrder = inOrder(rabbitTemplate);

        producer.publicarMascotaRegistrada(42L);

        inOrder.verify(rabbitTemplate).convertAndSend(
                RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY, "42");
        inOrder.verify(rabbitTemplate).convertAndSend(
                RabbitMQConfig.TOPIC_EXCHANGE, RabbitMQConfig.ROUTING_KEY, "42");
    }
}
