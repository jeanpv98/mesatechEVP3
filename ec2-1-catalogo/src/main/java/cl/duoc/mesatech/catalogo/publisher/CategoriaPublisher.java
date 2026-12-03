package cl.duoc.mesatech.catalogo.publisher;

import cl.duoc.mesatech.catalogo.dto.CategoriaCreadaMensaje;
import cl.duoc.mesatech.catalogo.model.Categoria;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

/** Publicador RabbitMQ (EP2) con confirmacion del broker y deteccion de mensajes sin cola. */
@Component
public class CategoriaPublisher {

    private static final Logger log = LoggerFactory.getLogger(CategoriaPublisher.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;
    private final long timeoutSegundos;

    public CategoriaPublisher(RabbitTemplate rabbitTemplate,
                              @Value("${app.rabbitmq.exchange}") String exchange,
                              @Value("${app.rabbitmq.routing-key}") String routingKey,
                              @Value("${app.rabbitmq.confirm-timeout-seconds}") long timeoutSegundos) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
        this.timeoutSegundos = timeoutSegundos;
    }

    public CategoriaCreadaMensaje construirMensaje(Categoria categoria) {
        return CategoriaCreadaMensaje.builder()
                .eventId(UUID.randomUUID().toString())
                .tipoEvento("CATEGORIA_CREADA")
                .fechaEvento(Instant.now().toString())
                .categoriaId(categoria.getId())
                .nombre(categoria.getNombre())
                .build();
    }

    /** @throws AmqpException si el broker no confirma o no puede encaminar el mensaje a una cola */
    public void publicarCategoriaCreada(CategoriaCreadaMensaje mensaje) {
        CorrelationData correlation = new CorrelationData(mensaje.getEventId());

        rabbitTemplate.convertAndSend(exchange, routingKey, mensaje, m -> {
            m.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            m.getMessageProperties().setMessageId(mensaje.getEventId());
            m.getMessageProperties().setType(mensaje.getTipoEvento());
            m.getMessageProperties().setAppId("ms-catalogo");
            return m;
        }, correlation);

        try {
            CorrelationData.Confirm confirm = correlation.getFuture().get(timeoutSegundos, TimeUnit.SECONDS);
            if (!confirm.ack()) {
                throw new AmqpException("RabbitMQ no confirmo la publicacion: " + confirm.reason());
            }
            if (correlation.getReturned() != null) {
                throw new AmqpException("RabbitMQ no pudo encaminar el mensaje a ninguna cola");
            }
            log.info("Evento RabbitMQ confirmado eventId={} categoriaId={}",
                    mensaje.getEventId(), mensaje.getCategoriaId());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new AmqpException("Publicacion interrumpida", e);
        } catch (ExecutionException | TimeoutException e) {
            throw new AmqpException("Sin confirmacion de RabbitMQ: " + e.getClass().getSimpleName(), e);
        }
    }
}
