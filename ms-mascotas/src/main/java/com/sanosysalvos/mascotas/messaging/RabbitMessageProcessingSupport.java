package com.sanosysalvos.mascotas.messaging;

import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
public class RabbitMessageProcessingSupport {

    private static final Logger log =
            LoggerFactory.getLogger(RabbitMessageProcessingSupport.class);
    private static final int MAX_ATTEMPTS = 3;

    private final RabbitDlqFailureSimulator failureSimulator;

    public RabbitMessageProcessingSupport(RabbitDlqFailureSimulator failureSimulator) {
        this.failureSimulator = failureSimulator;
    }

    public void process(
            String messageId,
            String sourceQueue,
            String deadLetterQueue,
            String failureProperty,
            Channel channel,
            long deliveryTag,
            Runnable processor) {
        log.info("[RABBITMQ] Mensaje recibido en cola {}: ID {}",
                sourceQueue, messageId);

        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            log.info("[RABBITMQ] Cola {}, ID {}, intento {}/{}",
                    sourceQueue, messageId, attempt, MAX_ATTEMPTS);
            try {
                if (failureSimulator.shouldFail(failureProperty, messageId)) {
                    throw new IllegalStateException(
                            "Fallo de prueba DLQ solicitado para el mensaje");
                }
                processor.run();
            } catch (Exception exception) {
                log.error("[RABBITMQ] Error de procesamiento: cola={}, ID={}, "
                                + "intento={}/{}",
                        sourceQueue, messageId, attempt, MAX_ATTEMPTS, exception);
                if (attempt == MAX_ATTEMPTS) {
                    reject(channel, deliveryTag, messageId, sourceQueue, deadLetterQueue);
                    return;
                }
                continue;
            }

            try {
                channel.basicAck(deliveryTag, false);
                log.info("[RABBITMQ] ACK exitoso: cola={}, ID={}",
                        sourceQueue, messageId);
                return;
            } catch (Exception exception) {
                log.error("[RABBITMQ] No se pudo enviar ACK: cola={}, ID={}",
                        sourceQueue, messageId, exception);
                throw new IllegalStateException(
                        "No fue posible enviar el ACK del mensaje a RabbitMQ",
                        exception);
            }
        }
    }

    private void reject(
            Channel channel,
            long deliveryTag,
            String messageId,
            String sourceQueue,
            String deadLetterQueue) {
        try {
            channel.basicNack(deliveryTag, false, false);
            log.warn("[RABBITMQ] NACK definitivo: cola={}, ID={}, "
                            + "requeue=false, DLQ esperada={}",
                    sourceQueue, messageId, deadLetterQueue);
        } catch (Exception exception) {
            log.error("[RABBITMQ] No se pudo enviar NACK: cola={}, ID={}, "
                            + "DLQ esperada={}",
                    sourceQueue, messageId, deadLetterQueue, exception);
            throw new IllegalStateException(
                    "No fue posible enviar el NACK del mensaje a RabbitMQ",
                    exception);
        }
    }
}
