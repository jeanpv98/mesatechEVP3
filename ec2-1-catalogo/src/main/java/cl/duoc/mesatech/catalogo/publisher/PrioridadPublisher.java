package cl.duoc.mesatech.catalogo.publisher;

import cl.duoc.mesatech.catalogo.dto.PrioridadRenombradaEvento;
import cl.duoc.mesatech.catalogo.kafka.KafkaEventPublisher;
import cl.duoc.mesatech.catalogo.model.Prioridad;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/** Origina el evento Kafka de la operacion "cambia el nombre de una prioridad". key = prioridadId. */
@Component
public class PrioridadPublisher {

    private final KafkaEventPublisher publisher;
    private final String topic;

    public PrioridadPublisher(KafkaEventPublisher publisher,
                              @Value("${app.kafka.topics.prioridad-renombrada}") String topic) {
        this.publisher = publisher;
        this.topic = topic;
    }

    public String publicarRenombrada(Prioridad prioridad, String nombreAnterior) {
        PrioridadRenombradaEvento evento = PrioridadRenombradaEvento.builder()
                .eventId(UUID.randomUUID().toString())
                .tipoEvento("PRIORIDAD_RENOMBRADA")
                .fechaOperacion(Instant.now())
                .prioridadId(prioridad.getId())
                .nombreAnterior(nombreAnterior)
                .nombreNuevo(prioridad.getNombre())
                .build();

        publisher.publicar(topic, String.valueOf(prioridad.getId()), evento.getEventId(), evento);
        return evento.getEventId();
    }
}
