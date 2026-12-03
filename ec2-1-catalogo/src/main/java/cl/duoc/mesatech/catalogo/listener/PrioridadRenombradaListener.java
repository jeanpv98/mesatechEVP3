package cl.duoc.mesatech.catalogo.listener;

import cl.duoc.mesatech.catalogo.dto.PrioridadRenombradaEvento;
import cl.duoc.mesatech.catalogo.kafka.Demora;
import cl.duoc.mesatech.catalogo.kafka.OperacionLog;
import cl.duoc.mesatech.catalogo.service.RevisionPrioridadService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

/**
 * Consume mesatech.prioridad.renombrada. Recibe el DTO tipado; @Valid se ejecuta ANTES de
 * entrar al metodo. Si el contrato no se cumple el metodo no corre: el error handler
 * registra campo y motivo y envia el registro a <topico>.dlt.
 */
@Component
public class PrioridadRenombradaListener {

    private final RevisionPrioridadService service;
    private final OperacionLog operacionLog;
    private final String grupo;
    private final long demoraMs;

    public PrioridadRenombradaListener(RevisionPrioridadService service,
                                       OperacionLog operacionLog,
                                       @Value("${app.kafka.groups.revision}") String grupo,
                                       @Value("${app.kafka.delay-ms.prioridad}") long demoraMs) {
        this.service = service;
        this.operacionLog = operacionLog;
        this.grupo = grupo;
        this.demoraMs = demoraMs;
    }

    @KafkaListener(
            id = "listener-prioridad-renombrada",
            clientIdPrefix = "catalogo-prioridad",
            topics = "${app.kafka.topics.prioridad-renombrada}",
            groupId = "${app.kafka.groups.revision}",
            concurrency = "${app.kafka.concurrency.prioridad}",
            containerFactory = "kafkaListenerContainerFactory")
    public void consumir(@Payload @Valid PrioridadRenombradaEvento evento,
                         @Header(KafkaHeaders.RECEIVED_TOPIC) String topic,
                         @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
                         @Header(KafkaHeaders.OFFSET) long offset,
                         @Header(value = KafkaHeaders.RECEIVED_KEY, required = false) String key) {

        Demora.aplicar(demoraMs);

        try {
            RevisionPrioridadService.Resultado r = service.registrar(evento, topic, particion, offset, key);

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
            // otro hilo ya guardo este eventId: es un duplicado, no un error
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
