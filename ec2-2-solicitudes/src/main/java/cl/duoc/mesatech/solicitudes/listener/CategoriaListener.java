package cl.duoc.mesatech.solicitudes.listener;

import cl.duoc.mesatech.solicitudes.dto.CategoriaCreadaMensaje;
import cl.duoc.mesatech.solicitudes.service.CategoriaLocalService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/** Consumidor RabbitMQ (EP2): guarda la copia local de la categoria y confirma (ack) al terminar. */
@Component
public class CategoriaListener {

    private static final Logger log = LoggerFactory.getLogger(CategoriaListener.class);

    private final CategoriaLocalService service;

    public CategoriaListener(CategoriaLocalService service) {
        this.service = service;
    }

    @RabbitListener(queues = "${app.rabbitmq.queue}")
    public void consumir(CategoriaCreadaMensaje mensaje) {
        if (mensaje == null
                || mensaje.getCategoriaId() == null
                || mensaje.getNombre() == null || mensaje.getNombre().isBlank()
                || mensaje.getEventId() == null || mensaje.getEventId().isBlank()) {
            // evento incompleto: reintentar no lo arregla, se descarta sin reencolar
            throw new AmqpRejectAndDontRequeueException("Evento CATEGORIA_CREADA incompleto");
        }

        service.guardarCategoria(mensaje);
        log.info("Categoria {} guardada en Solicitudes (eventId={})",
                mensaje.getCategoriaId(), mensaje.getEventId());
    }
}
