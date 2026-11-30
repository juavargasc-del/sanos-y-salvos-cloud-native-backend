package com.sanosysalvos.mascotas.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.core.AcknowledgeMode;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String EXCHANGE = "mascotas.exchange";
    public static final String QUEUE = "mascotas.registradas.queue";
    public static final String ROUTING_KEY = "mascota.registrada";
    public static final String DLX = "mascotas.dlx";
    public static final String DLQ = "mascotas.registradas.dlq";
    public static final String DLQ_ROUTING_KEY = "mascota.registrada.error";
    public static final String TOPIC_EXCHANGE = "mascotas.eventos.topic";
    public static final String NOTIFICACIONES_QUEUE = "mascotas.notificaciones.queue";
    public static final String NOTIFICACIONES_DLQ = "mascotas.notificaciones.dlq";
    public static final String NOTIFICACIONES_DLQ_ROUTING_KEY =
            "mascota.notificaciones.error";
    public static final String AUDITORIA_QUEUE = "mascotas.auditoria.queue";
    public static final String AUDITORIA_DLQ = "mascotas.auditoria.dlq";
    public static final String AUDITORIA_DLQ_ROUTING_KEY = "mascota.auditoria.error";

    @Bean
    public DirectExchange mascotasExchange() {
        return new DirectExchange(EXCHANGE);
    }

    @Bean
    public Queue mascotasQueue() {
        return QueueBuilder.durable(QUEUE)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key", DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Binding mascotasBinding(
            @Qualifier("mascotasQueue") Queue mascotasQueue,
            @Qualifier("mascotasExchange") DirectExchange mascotasExchange) {

        return BindingBuilder
                .bind(mascotasQueue)
                .to(mascotasExchange)
                .with(ROUTING_KEY);
    }

    @Bean
    public DirectExchange mascotasDeadLetterExchange() {
        return new DirectExchange(DLX);
    }

    @Bean
    public Queue mascotasDeadLetterQueue() {
        return QueueBuilder.durable(DLQ).build();
    }

    @Bean
    public Binding mascotasDeadLetterBinding(
            @Qualifier("mascotasDeadLetterQueue") Queue mascotasDeadLetterQueue,
            @Qualifier("mascotasDeadLetterExchange")
            DirectExchange mascotasDeadLetterExchange) {

        return BindingBuilder
                .bind(mascotasDeadLetterQueue)
                .to(mascotasDeadLetterExchange)
                .with(DLQ_ROUTING_KEY);
    }

    @Bean
    public TopicExchange mascotasEventosTopicExchange() {
        return new TopicExchange(TOPIC_EXCHANGE);
    }

    @Bean
    public Queue mascotasNotificacionesQueue() {
        return QueueBuilder.durable(NOTIFICACIONES_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key",
                        NOTIFICACIONES_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue mascotasNotificacionesDlq() {
        return QueueBuilder.durable(NOTIFICACIONES_DLQ).build();
    }

    @Bean
    public Binding mascotasNotificacionesBinding(
            @Qualifier("mascotasNotificacionesQueue") Queue queue,
            @Qualifier("mascotasEventosTopicExchange") TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with("mascota.registrada");
    }

    @Bean
    public Binding mascotasNotificacionesDeadLetterBinding(
            @Qualifier("mascotasNotificacionesDlq") Queue queue,
            @Qualifier("mascotasDeadLetterExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(NOTIFICACIONES_DLQ_ROUTING_KEY);
    }

    @Bean
    public Queue mascotasAuditoriaQueue() {
        return QueueBuilder.durable(AUDITORIA_QUEUE)
                .withArgument("x-dead-letter-exchange", DLX)
                .withArgument("x-dead-letter-routing-key",
                        AUDITORIA_DLQ_ROUTING_KEY)
                .build();
    }

    @Bean
    public Queue mascotasAuditoriaDlq() {
        return QueueBuilder.durable(AUDITORIA_DLQ).build();
    }

    @Bean
    public Binding mascotasAuditoriaBinding(
            @Qualifier("mascotasAuditoriaQueue") Queue queue,
            @Qualifier("mascotasEventosTopicExchange") TopicExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with("mascota.*");
    }

    @Bean
    public Binding mascotasAuditoriaDeadLetterBinding(
            @Qualifier("mascotasAuditoriaDlq") Queue queue,
            @Qualifier("mascotasDeadLetterExchange") DirectExchange exchange) {
        return BindingBuilder.bind(queue)
                .to(exchange)
                .with(AUDITORIA_DLQ_ROUTING_KEY);
    }

    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory) {
        SimpleRabbitListenerContainerFactory factory =
                new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setAcknowledgeMode(AcknowledgeMode.MANUAL);
        return factory;
    }
}