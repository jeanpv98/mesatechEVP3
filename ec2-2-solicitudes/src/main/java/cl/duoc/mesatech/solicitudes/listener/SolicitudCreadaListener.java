package cl.duoc.mesatech.solicitudes.listener;

import cl.duoc.mesatech.solicitudes.dto.SolicitudCreadaEvento;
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

/**
 * Consume mesatech.solicitud.creada. El DTO llega tipado y @Valid se ejecuta antes de entrar al
 * metodo: si el contrato no se cumple el metodo no corre y el error handler envia el registro a
 * mesatech.solicitud.creada.dlt dejando campo y motivo en el log.
 */
@Component
public class SolicitudCreadaListener {

    private final SeguimientoService service;
    private final OperacionLog operacionLog;
    private final String grupo;
    private final long demoraMs;

    public SolicitudCreadaListener(SeguimientoService service,
                                   OperacionLog operacionLog,
                                   @Value("${app.kafka.groups.atencion}") String grupo,
                                   @Value("${app.kafka.delay-ms.creada}") long demoraMs) {
        this.service = service;
        this.operacionLog = operacionLog;
        this.grupo = grupo;
        this.demoraMs = demoraMs;
    }

    @KafkaListener(
            id = "listener-solicitud-creada",
            clientIdPrefix = "solicitudes-creada",
            topics = "${app.kafka.topics.solicitud-creada}",
            groupId = "${app.kafka.groups.atencion}",
            concurrency = "${app.kafka.concurrency.creada}",
            containerFactory = "kafkaListenerContainerFactory")
    public void consumir(@Payload @Valid SolicitudCreadaEvento evento,
                         @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                         @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
                         @Header(KafkaHeaders.OFFSET) long offset,
                         @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {

        Demora.aplicar(demoraMs);

        try {
            SeguimientoService.Resultado r = service.registrarCreada(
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
