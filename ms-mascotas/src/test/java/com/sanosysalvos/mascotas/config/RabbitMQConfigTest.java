package com.sanosysalvos.mascotas.config;

import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class RabbitMQConfigTest {

    private final RabbitMQConfig config = new RabbitMQConfig();

    @Test
    void topologia_debeDeclararTresColasPrincipalesDurablesConDlx() {
        assertMainQueue(config.mascotasQueue(),
                RabbitMQConfig.QUEUE, RabbitMQConfig.DLQ_ROUTING_KEY);
        assertMainQueue(config.mascotasNotificacionesQueue(),
                RabbitMQConfig.NOTIFICACIONES_QUEUE,
                RabbitMQConfig.NOTIFICACIONES_DLQ_ROUTING_KEY);
        assertMainQueue(config.mascotasAuditoriaQueue(),
                RabbitMQConfig.AUDITORIA_QUEUE,
                RabbitMQConfig.AUDITORIA_DLQ_ROUTING_KEY);
    }

    @Test
    void topologia_debeDeclararTresDlqDurables() {
        assertDeadLetterQueue(config.mascotasDeadLetterQueue(), RabbitMQConfig.DLQ);
        assertDeadLetterQueue(
                config.mascotasNotificacionesDlq(), RabbitMQConfig.NOTIFICACIONES_DLQ);
        assertDeadLetterQueue(config.mascotasAuditoriaDlq(), RabbitMQConfig.AUDITORIA_DLQ);
    }

    @Test
    void topologia_debeConservarDirectYAgregarTopicConSusBindings() {
        DirectExchange directExchange = config.mascotasExchange();
        DirectExchange deadLetterExchange = config.mascotasDeadLetterExchange();
        var topicExchange = config.mascotasEventosTopicExchange();

        assertEquals(RabbitMQConfig.EXCHANGE, directExchange.getName());
        assertEquals("direct", directExchange.getType());
        assertEquals(RabbitMQConfig.DLX, deadLetterExchange.getName());
        assertEquals("direct", deadLetterExchange.getType());
        assertEquals(RabbitMQConfig.TOPIC_EXCHANGE, topicExchange.getName());
        assertEquals("topic", topicExchange.getType());
        assertTrue(topicExchange.isDurable());

        assertBinding(config.mascotasBinding(
                config.mascotasQueue(), directExchange),
                RabbitMQConfig.EXCHANGE,
                RabbitMQConfig.QUEUE,
                RabbitMQConfig.ROUTING_KEY);
        assertBinding(config.mascotasNotificacionesBinding(
                config.mascotasNotificacionesQueue(), topicExchange),
                RabbitMQConfig.TOPIC_EXCHANGE,
                RabbitMQConfig.NOTIFICACIONES_QUEUE,
                "mascota.registrada");
        assertBinding(config.mascotasAuditoriaBinding(
                config.mascotasAuditoriaQueue(), topicExchange),
                RabbitMQConfig.TOPIC_EXCHANGE,
                RabbitMQConfig.AUDITORIA_QUEUE,
                "mascota.*");
    }

    @Test
    void topologia_debeEnlazarCadaDlqAlDlxConRoutingKeyIndependiente() {
        DirectExchange deadLetterExchange = config.mascotasDeadLetterExchange();

        assertBinding(config.mascotasDeadLetterBinding(
                config.mascotasDeadLetterQueue(), deadLetterExchange),
                RabbitMQConfig.DLX,
                RabbitMQConfig.DLQ,
                RabbitMQConfig.DLQ_ROUTING_KEY);
        assertBinding(config.mascotasNotificacionesDeadLetterBinding(
                config.mascotasNotificacionesDlq(), deadLetterExchange),
                RabbitMQConfig.DLX,
                RabbitMQConfig.NOTIFICACIONES_DLQ,
                RabbitMQConfig.NOTIFICACIONES_DLQ_ROUTING_KEY);
        assertBinding(config.mascotasAuditoriaDeadLetterBinding(
                config.mascotasAuditoriaDlq(), deadLetterExchange),
                RabbitMQConfig.DLX,
                RabbitMQConfig.AUDITORIA_DLQ,
                RabbitMQConfig.AUDITORIA_DLQ_ROUTING_KEY);
    }

    @Test
    void listenerContainerFactory_debeUsarAckManual() {
        ConnectionFactory connectionFactory = mock(ConnectionFactory.class);

        SimpleRabbitListenerContainerFactory factory =
                config.rabbitListenerContainerFactory(connectionFactory);

        assertEquals(AcknowledgeMode.MANUAL,
                factory.createListenerContainer().getAcknowledgeMode());
    }

    private void assertMainQueue(Queue queue, String name, String deadLetterKey) {
        assertEquals(name, queue.getName());
        assertTrue(queue.isDurable());
        assertEquals(RabbitMQConfig.DLX,
                queue.getArguments().get("x-dead-letter-exchange"));
        assertEquals(deadLetterKey,
                queue.getArguments().get("x-dead-letter-routing-key"));
        assertFalse(queue.getArguments().containsKey("x-queue-type"));
    }

    private void assertDeadLetterQueue(Queue queue, String name) {
        assertEquals(name, queue.getName());
        assertTrue(queue.isDurable());
        assertFalse(queue.getArguments().containsKey("x-queue-type"));
    }

    private void assertBinding(
            Binding binding, String exchange, String queue, String routingKey) {
        assertEquals(exchange, binding.getExchange());
        assertEquals(queue, binding.getDestination());
        assertEquals(routingKey, binding.getRoutingKey());
    }
}
