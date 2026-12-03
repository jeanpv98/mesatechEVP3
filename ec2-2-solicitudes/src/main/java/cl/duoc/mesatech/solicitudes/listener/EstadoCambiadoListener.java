package cl.duoc.mesatech.solicitudes.listener;

import cl.duoc.mesatech.solicitudes.dto.EstadoCambiadoEvento;
import cl.duoc.mesatech.solicitudes.kafka.Demora;
import cl.duoc.mesatech.solicitudes.kafka.OperacionLog;
import cl.duoc.mesatech.solicitudes.service.SeguimientoService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/** Consume mesatech.solicitud.estado-cambiado (mismas garantias que SolicitudCreadaListener). */
@Component
public class EstadoCambiadoListener {

    private final SeguimientoService service;
    private final OperacionLog operacionLog;
    private final String grupo;
    private final long demoraMs;

    public EstadoCambiadoListener(SeguimientoService service,
                                  OperacionLog operacionLog,
                                  @Value("${app.kafka.groups.estados}") String grupo,
                                  @Value("${app.kafka.delay-ms.estado}") long demoraMs) {
        this.service = service;
        this.operacionLog = operacionLog;
        this.grupo = grupo;
        this.demoraMs = demoraMs;
    }

    @KafkaListener(
            id = "listener-estado-cambiado",
            clientIdPrefix = "solicitudes-estado",
            topics = "${app.kafka.topics.solicitud-estado-cambiado}",
            groupId = "${app.kafka.groups.estados}",
            concurrency = "${app.kafka.concurrency.estado}",
            containerFactory = "kafkaListenerContainerFactory")
    public void consumir(@Payload @Valid EstadoCambiadoEvento evento,
                         @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                         @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
                         @Header(KafkaHeaders.OFFSET) long offset,
                         @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {

        Demora.aplicar(demoraMs);

        try {
            SeguimientoService.Resultado r = service.registrarEstado(
                    evento, new SeguimientoService.Origen(topic, particion, offset, key));

            operacionLog.registrar("INFO",
                    "rol", "CONSUMIDOR",
                    "grupo", grupo,
                    "topico", topic,
                    "particion", particion,
                    "offset", offset,
                    "key", key,
                    "eventId", evento.getEventId(),
                    "resultado", r.duplicado() ? "DUPLICADO_IGNORADO" : "PROCESADO",
                    "decision", r.decision());

        } catch (DataIntegrityViolationException e) {
            operacionLog.registrar("WARN",
                    "rol", "CONSUMIDOR",
                    "grupo", grupo,
                    "topico", topic,
                    "particion", particion,
                    "offset", offset,
                    "key", key,
                    "eventId", evento.getEventId(),
                    "resultado", "DUPLICADO_IGNORADO");
        }
    }
}
