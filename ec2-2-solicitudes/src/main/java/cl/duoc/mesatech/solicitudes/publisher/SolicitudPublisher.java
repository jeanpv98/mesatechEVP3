package cl.duoc.mesatech.solicitudes.publisher;

import cl.duoc.mesatech.solicitudes.dto.EstadoCambiadoEvento;
import cl.duoc.mesatech.solicitudes.dto.SolicitudCreadaEvento;
import cl.duoc.mesatech.solicitudes.kafka.KafkaEventPublisher;
import cl.duoc.mesatech.solicitudes.model.EstadoSolicitud;
import cl.duoc.mesatech.solicitudes.model.Solicitud;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/** Origina los eventos Kafka de las operaciones reales. key = solicitudId en ambos topicos. */
@Component
public class SolicitudPublisher {

    private final KafkaEventPublisher publisher;
    private final String topicCreada;
    private final String topicEstado;

    public SolicitudPublisher(KafkaEventPublisher publisher,
                              @Value("${app.kafka.topics.solicitud-creada}") String topicCreada,
                              @Value("${app.kafka.topics.solicitud-estado-cambiado}") String topicEstado) {
        this.publisher = publisher;
        this.topicCreada = topicCreada;
        this.topicEstado = topicEstado;
    }

    public String publicarCreada(Solicitud s) {
        SolicitudCreadaEvento evento = SolicitudCreadaEvento.builder()
                .eventId(UUID.randomUUID().toString())
                .tipoEvento("SOLICITUD_CREADA")
                .fechaOperacion(Instant.now())
                .solicitudId(s.getId())
                .categoriaId(s.getCategoriaId())
                .prioridadId(s.getPrioridadId())
                .prioridadNombre(s.getPrioridadNombre())
                .prioridadNivel(s.getPrioridadNivel())
                .build();
        publisher.publicar(topicCreada, String.valueOf(s.getId()), evento.getEventId(), evento);
        return evento.getEventId();
    }

    public String publicarEstado(Solicitud s, EstadoSolicitud anterior) {
        EstadoCambiadoEvento evento = EstadoCambiadoEvento.builder()
                .eventId(UUID.randomUUID().toString())
                .tipoEvento("ESTADO_CAMBIADO")
                .fechaOperacion(Instant.now())
                .solicitudId(s.getId())
                .estadoAnterior(anterior.name())
                .estadoNuevo(s.getEstado().name())
                .build();
        publisher.publicar(topicEstado, String.valueOf(s.getId()), evento.getEventId(), evento);
        return evento.getEventId();
    }
}
